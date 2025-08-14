package vn.fit.iuh.thesis_service.services.registration;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.devh.boot.grpc.client.inject.GrpcClient;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.fit.iuh.thesis_service.constants.enums.AcademicDegree;
import vn.fit.iuh.thesis_service.constants.enums.AssignmentStatus;
import vn.fit.iuh.thesis_service.domain.academic.ClassGroup;
import vn.fit.iuh.thesis_service.domain.academic.Cohort;
import vn.fit.iuh.thesis_service.domain.academic.Faculty;
import vn.fit.iuh.thesis_service.domain.academic.Major;
import vn.fit.iuh.thesis_service.domain.academic.Topic;
import vn.fit.iuh.thesis_service.domain.registration.StudentRegistration;
import vn.fit.iuh.thesis_service.dtos.request.registration.StudentRegistrationRequest;
import vn.fit.iuh.thesis_service.dtos.response.academic.PaginationResponse;
import vn.fit.iuh.thesis_service.dtos.response.registration.StudentRegistrationByPeriodResponse;
import vn.fit.iuh.thesis_service.dtos.response.registration.StudentRegistrationOverviewResponse;
import vn.fit.iuh.thesis_service.dtos.response.registration.StudentRegistrationResponse;
import vn.fit.iuh.thesis_service.exceptions.DuplicateResourceException;
import vn.fit.iuh.thesis_service.exceptions.ResourceNotFoundException;
import vn.fit.iuh.thesis_service.mappers.registration.StudentRegistrationMapper;
import vn.fit.iuh.thesis_service.repositories.academic.ClassGroupRepository;
import vn.fit.iuh.thesis_service.repositories.academic.CohortRepository;
import vn.fit.iuh.thesis_service.repositories.academic.FacultyRepository;
import vn.fit.iuh.thesis_service.repositories.academic.MajorRepository;
import vn.fit.iuh.thesis_service.repositories.academic.TopicRepository;
import vn.fit.iuh.thesis_service.repositories.registration.StudentRegistrationRepository;
import vn.fit.iuh.thesis_service.repositories.registration.SupervisorAssignmentRepository;
import vn.fit.iuh.thesis_service.services.PaginationService;
import vn.fit.iuh.thesis_service.utils.UserContextUtil;
import vn.iuh.grpc.FetcherUserByIdRequest;
import vn.iuh.grpc.FetcherUserByIdResponse;
import vn.iuh.grpc.StudentServiceGrpc;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class StudentRegistrationServiceImpl implements StudentRegistrationService {
    private final StudentRegistrationRepository studentRegistrationRepository;
    private final StudentRegistrationMapper studentRegistrationMapper;
    private final PaginationService paginationService;
    private final TopicRepository topicRepository;
    private final ClassGroupRepository classGroupRepository;
    private final FacultyRepository facultyRepository;
    private final MajorRepository majorRepository;
    private final CohortRepository cohortRepository;
    private final SupervisorAssignmentRepository supervisorAssignmentRepository;
    private final UserContextUtil userContextUtil;
    private final Map<String, Faculty> facultyCache = new ConcurrentHashMap<>();
    private final Map<String, Major> majorCache = new ConcurrentHashMap<>();
    private final Map<String, ClassGroup> classGroupCache = new ConcurrentHashMap<>();
    private final Map<String, Cohort> cohortCache = new ConcurrentHashMap<>();
    @GrpcClient("identity-service")
    private StudentServiceGrpc.StudentServiceBlockingStub userGrpcClientStudentServiceBlockingStub;

    @Override
    @Transactional(readOnly = true)
    public Optional<StudentRegistrationOverviewResponse> getOverviewByStudentId(String studentId) {
        log.info("[OVERVIEW] Fetching registration overview for studentId={}", studentId);

        StudentRegistration reg = studentRegistrationRepository
                .findTopByStudentIdOrderByAssignedDateDesc(studentId)
                .orElse(null);

        if (reg == null) {
            log.info("[OVERVIEW] No registration found for studentId={}", studentId);
            return Optional.empty();
        }

        log.debug("[OVERVIEW] Found registration with id={} for studentId={}", reg.getId(), studentId);

        Topic topic = null;
        if (reg.getTopicId() != null) {
            topic = topicRepository.findById(reg.getTopicId()).orElse(null);
            log.debug("[OVERVIEW] Retrieved topic info for topicId={}", reg.getTopicId());
        }

        StudentRegistrationOverviewResponse.TopicInfo topicInfo = null;
        if (topic != null) {
            topicInfo = StudentRegistrationOverviewResponse.TopicInfo.builder()
                    .id(topic.getId())
                    .title(topic.getTitle())
                    .titleEn(topic.getTitleEn())
                    .status(topic.getStatus())
                    .build();
        }

        log.debug("[OVERVIEW] Processing supervisor assignments for registrationId={}, assignmentCount={}",
                reg.getId(), reg.getSupervisorAssignmentIds() != null ? reg.getSupervisorAssignmentIds().size() : 0);

        List<StudentRegistrationOverviewResponse.SupervisorInfo> supervisors =
                supervisorAssignmentRepository
                        .findAllById(reg.getSupervisorAssignmentIds())
                        .stream()
                        .map(asg -> {
                            try {
                                FetcherUserByIdResponse sup = userGrpcClientStudentServiceBlockingStub
                                        .fetcherUserById(
                                                FetcherUserByIdRequest.newBuilder()
                                                        .setId(asg.getSupervisorId())
                                                        .build()
                                        );
                                log.debug("[OVERVIEW] Successfully fetched supervisor data for supervisorId={}", asg.getSupervisorId());
                                return StudentRegistrationOverviewResponse.SupervisorInfo.builder()
                                        .id(sup.getId())
                                        .fullName(sup.getFullName())
                                        .email(sup.getEmail())
                                        .mode(asg.getMode())
                                        .organization(sup.getOrganization())
                                        .status(asg.getStatus())
                                        .build();
                            } catch (Exception e) {
                                log.warn("[OVERVIEW] Failed to fetch supervisor data for supervisorId={}, error={}",
                                        asg.getSupervisorId(), e.getMessage());
                                return null;
                            }
                        })
                        .filter(Objects::nonNull)
                        .collect(Collectors.toList());

        var overview = StudentRegistrationOverviewResponse.builder()
                .registered(true)
                .status(reg.getRegistrationStatus())
                .topic(topicInfo)
                .supervisors(supervisors)
                .build();

        log.info("[OVERVIEW] Returning overview for studentId={}, registered={}, supervisorsCount={}",
                studentId, overview.isRegistered(), supervisors.size());
        return Optional.of(overview);
    }

    @Override
    @Transactional
    public StudentRegistrationResponse create(StudentRegistrationRequest request) {
        log.info("[CREATE-STUDENT-REGISTRATION] Creating student registration, studentId={}, topicId={}",
                request.getStudentId(), request.getTopicId());

        boolean exists = studentRegistrationRepository.existsByStudentIdAndTopicId(
                request.getStudentId(), request.getTopicId());

        if (exists) {
            log.warn("[CREATE-STUDENT-REGISTRATION] Duplicate registration attempt, studentId={}, topicId={}",
                    request.getStudentId(), request.getTopicId());
            throw new DuplicateResourceException(
                    String.format("Sinh viên %s đã đăng ký đề tài %s",
                            request.getStudentId(), request.getTopicId()));
        }

        try {
            log.debug("[CREATE-STUDENT-REGISTRATION] Mapping request to entity for studentId={}", request.getStudentId());
            StudentRegistration entity = studentRegistrationMapper.toEntity(request);
            StudentRegistration savedEntity = studentRegistrationRepository.save(entity);
            StudentRegistrationResponse response = studentRegistrationMapper.toResponse(savedEntity);

            log.info("[CREATE-STUDENT-REGISTRATION] Successfully created student registration, registrationId={}, studentId={}, topicId={}",
                    response.getId(), request.getStudentId(), request.getTopicId());
            return response;

        } catch (Exception e) {
            log.error("[CREATE-STUDENT-REGISTRATION] Failed to create student registration, studentId={}, topicId={}, error={}",
                    request.getStudentId(), request.getTopicId(), e.getMessage());
            throw new RuntimeException("Không thể tạo đăng ký sinh viên", e);
        }
    }

    @Override
    @Transactional
    public StudentRegistrationResponse update(String id, StudentRegistrationRequest request) {
        log.info("[UPDATE-STUDENT-REGISTRATION] Updating student registration, registrationId={}, studentId={}, topicId={}",
                id, request.getStudentId(), request.getTopicId());

        StudentRegistration entity = studentRegistrationRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("[UPDATE-STUDENT-REGISTRATION] Registration not found, registrationId={}", id);
                    return new ResourceNotFoundException("Student Registration", "id", id);
                });

        log.debug("[UPDATE-STUDENT-REGISTRATION] Found existing registration, checking for duplicates");

        if (!entity.getStudentId().equals(request.getStudentId()) ||
                !entity.getTopicId().equals(request.getTopicId())) {

            boolean exists = studentRegistrationRepository.existsByStudentIdAndTopicIdAndIdNot(
                    request.getStudentId(), request.getTopicId(), id);

            if (exists) {
                log.warn("[UPDATE-STUDENT-REGISTRATION] Update would create duplicate, registrationId={}, studentId={}, topicId={}",
                        id, request.getStudentId(), request.getTopicId());
                throw new DuplicateResourceException(
                        String.format("Sinh viên %s đã đăng ký đề tài %s",
                                request.getStudentId(), request.getTopicId()));
            }
        }

        try {
            log.debug("[UPDATE-STUDENT-REGISTRATION] Mapping request to entity for update");
            StudentRegistration updated = studentRegistrationMapper.toEntity(request);
            updated.setId(id);
            StudentRegistration savedEntity = studentRegistrationRepository.save(updated);
            StudentRegistrationResponse response = studentRegistrationMapper.toResponse(savedEntity);

            log.info("[UPDATE-STUDENT-REGISTRATION] Successfully updated student registration, registrationId={}, studentId={}, topicId={}",
                    response.getId(), request.getStudentId(), request.getTopicId());
            return response;

        } catch (Exception e) {
            log.error("[UPDATE-STUDENT-REGISTRATION] Failed to update student registration, registrationId={}, error={}",
                    id, e.getMessage());
            throw new RuntimeException("Không thể cập nhật đăng ký sinh viên", e);
        }
    }

    @Override
    @Transactional
    public void delete(String id) {
        log.info("[DELETE-STUDENT-REGISTRATION] Deleting student registration, registrationId={}", id);

        if (!studentRegistrationRepository.existsById(id)) {
            log.error("[DELETE-STUDENT-REGISTRATION] Registration not found for deletion, registrationId={}", id);
            throw new ResourceNotFoundException("Student Registration", "id", id);
        }

        try {
            studentRegistrationRepository.deleteById(id);
            log.info("[DELETE-STUDENT-REGISTRATION] Successfully deleted student registration, registrationId={}", id);
        } catch (Exception e) {
            log.error("[DELETE-STUDENT-REGISTRATION] Failed to delete student registration, registrationId={}, error={}",
                    id, e.getMessage());
            throw new RuntimeException("Không thể xóa đăng ký sinh viên", e);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public StudentRegistrationResponse findById(String id) {
        log.info("[FIND-STUDENT-REGISTRATION-BY-ID] Finding student registration, registrationId={}", id);

        StudentRegistrationResponse response = studentRegistrationRepository.findById(id)
                .map(studentRegistrationMapper::toResponse)
                .orElseThrow(() -> {
                    log.error("[FIND-STUDENT-REGISTRATION-BY-ID] Registration not found, registrationId={}", id);
                    return new ResourceNotFoundException("Student Registration", "id", id);
                });

        log.info("[FIND-STUDENT-REGISTRATION-BY-ID] Successfully found registration, registrationId={}", id);
        return response;
    }

    @Override
    @Transactional(readOnly = true)
    public PaginationResponse<StudentRegistrationResponse> findAll(int page, int pageSize) {
        log.info("[FIND-ALL-STUDENT-REGISTRATIONS] Finding all student registrations, page={}, pageSize={}",
                page, pageSize);

        try {
            Pageable pageable = paginationService.createPageable(page, pageSize);
            Page<StudentRegistrationResponse> registrationPage = studentRegistrationRepository.findAll(pageable)
                    .map(studentRegistrationMapper::toResponse);
            PaginationResponse<StudentRegistrationResponse> response = paginationService.paginate(registrationPage);

            log.info("[FIND-ALL-STUDENT-REGISTRATIONS] Successfully retrieved student registrations, totalElements={}, totalPages={}, currentPage={}",
                    response.getTotalElements(), response.getTotalPages(), response.getCurrentPage());
            return response;

        } catch (Exception e) {
            log.error("[FIND-ALL-STUDENT-REGISTRATIONS] Failed to retrieve student registrations, page={}, pageSize={}, error={}",
                    page, pageSize, e.getMessage());
            throw new RuntimeException("Không thể lấy danh sách đăng ký sinh viên", e);
        }
    }

    @Override
    public List<StudentRegistrationResponse> findByStudentId(String studentId) {
        log.info("[FIND-BY-STUDENT-ID] Tìm đăng ký theo studentId={}", studentId);

        List<StudentRegistration> registrations = studentRegistrationRepository.findByStudentId(studentId);

        if (registrations.isEmpty()) {
            log.info("[FIND-BY-STUDENT-ID] Không tìm thấy đăng ký nào cho studentId={}", studentId);
            return Collections.emptyList();
        }

        log.debug("[FIND-BY-STUDENT-ID] Found {} registrations, mapping to responses", registrations.size());

        List<StudentRegistrationResponse> responses = registrations.stream()
                .map(studentRegistrationMapper::toResponse)
                .collect(Collectors.toList());

        log.info("[FIND-BY-STUDENT-ID] Trả về {} kết quả cho studentId={}", responses.size(), studentId);
        return responses;
    }

    @Override
    @Transactional(readOnly = true)
    public PaginationResponse<StudentRegistrationResponse> findByTopicId(String topicId, int page, int pageSize) {
        log.info("[FIND-BY-TOPIC-ID] Finding registrations by topic, topicId={}, page={}, pageSize={}",
                topicId, page, pageSize);

        try {
            Pageable pageable = paginationService.createPageable(page, pageSize);
            Page<StudentRegistration> registrationPage = studentRegistrationRepository.findByTopicId(topicId, pageable);

            if (registrationPage.isEmpty()) {
                log.info("[FIND-BY-TOPIC-ID] No registrations found for topic, topicId={}", topicId);
            } else {
                log.debug("[FIND-BY-TOPIC-ID] Found {} registrations for topic", registrationPage.getTotalElements());
            }

            Page<StudentRegistrationResponse> responsePage = registrationPage.map(studentRegistrationMapper::toResponse);
            PaginationResponse<StudentRegistrationResponse> response = paginationService.paginate(responsePage);

            log.info("[FIND-BY-TOPIC-ID] Retrieved registrations by topic, topicId={}, totalElements={}, totalPages={}, currentPage={}",
                    topicId, response.getTotalElements(), response.getTotalPages(), response.getCurrentPage());
            return response;

        } catch (Exception e) {
            log.error("[FIND-BY-TOPIC-ID] Failed to retrieve registrations by topic, topicId={}, error={}",
                    topicId, e.getMessage());
            throw new RuntimeException("Không thể lấy danh sách đăng ký cho đề tài", e);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public PaginationResponse<StudentRegistrationByPeriodResponse> getStudentRegistrationByPeriod(String periodId, int page, int pageSize) {
        log.info("[GET-STUDENT-REGISTRATION-BY-PERIOD] Finding registrations by period, periodId={}, page={}, pageSize={}",
                periodId, page, pageSize);

        try {
            Pageable pageable = paginationService.createPageable(page, pageSize);
            Page<StudentRegistration> registrationPage = studentRegistrationRepository.findByRegistrationPeriodId(periodId, pageable);

            if (registrationPage.isEmpty()) {
                log.info("[GET-STUDENT-REGISTRATION-BY-PERIOD] No registrations found for period, periodId={}", periodId);
                return paginationService.paginate(Page.empty());
            }

            log.debug("[GET-STUDENT-REGISTRATION-BY-PERIOD] Found {} registrations, fetching student data",
                    registrationPage.getTotalElements());

            List<String> studentIds = registrationPage.getContent().stream()
                    .map(StudentRegistration::getStudentId)
                    .toList();

            log.debug("[GET-STUDENT-REGISTRATION-BY-PERIOD] Fetching data for {} students", studentIds.size());

            Map<String, FetcherUserByIdResponse> studentMap = new HashMap<>();
            for (String studentId : studentIds) {
                try {
                    FetcherUserByIdResponse student = userGrpcClientStudentServiceBlockingStub
                            .fetcherUserById(FetcherUserByIdRequest.newBuilder()
                                    .setId(studentId)
                                    .build());
                    studentMap.put(studentId, student);
                    log.debug("[GET-STUDENT-REGISTRATION-BY-PERIOD] Successfully fetched data for studentId={}", studentId);
                } catch (Exception e) {
                    log.warn("[GET-STUDENT-REGISTRATION-BY-PERIOD] Failed to fetch student data for studentId={}, error={}",
                            studentId, e.getMessage());
                }
            }

            log.debug("[GET-STUDENT-REGISTRATION-BY-PERIOD] Successfully fetched data for {} out of {} students",
                    studentMap.size(), studentIds.size());

            Page<StudentRegistrationByPeriodResponse> responsePage = registrationPage.map(registration ->
                    transformToRegistrationResponse(registration, studentMap));

            PaginationResponse<StudentRegistrationByPeriodResponse> response = paginationService.paginate(responsePage);

            log.info("[GET-STUDENT-REGISTRATION-BY-PERIOD] Successfully retrieved registrations by period, periodId={}, totalElements={}, totalPages={}, currentPage={}",
                    periodId, response.getTotalElements(), response.getTotalPages(), response.getCurrentPage());
            return response;

        } catch (Exception e) {
            log.error("[GET-STUDENT-REGISTRATION-BY-PERIOD] Failed to retrieve registrations by period, periodId={}, error={}",
                    periodId, e.getMessage());
            throw new RuntimeException("Không thể lấy danh sách đăng ký theo kỳ", e);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public PaginationResponse<StudentRegistrationByPeriodResponse> getStudentRegistrationByPeriodWithFilters(
            String periodId,
            String studentRole,
            String facultyId,
            int page,
            int pageSize) {

        log.info("[GET-STUDENT-REGISTRATION-BY-PERIOD-WITH-FILTERS] Finding registrations with filters, periodId={}, studentRole={}, facultyId={}, page={}, pageSize={}",
                periodId, studentRole, facultyId, page, pageSize);

        try {
            Pageable pageable = paginationService.createPageable(page, pageSize);

            final String effectiveFacultyId = (facultyId != null && !facultyId.isBlank())
                    ? facultyId
                    : userContextUtil.getCurrentUserFacultyId();

            log.debug("[GET-STUDENT-REGISTRATION-BY-PERIOD-WITH-FILTERS] Using effective facultyId={}", effectiveFacultyId);

            if (effectiveFacultyId == null && studentRole == null) {
                log.info("[GET-STUDENT-REGISTRATION-BY-PERIOD-WITH-FILTERS] No filters applied, falling back to basic method");
                return getStudentRegistrationByPeriod(periodId, page, pageSize);
            }

            List<StudentRegistration> allRegistrations = studentRegistrationRepository.findByRegistrationPeriodId(periodId);

            if (allRegistrations.isEmpty()) {
                log.info("[GET-STUDENT-REGISTRATION-BY-PERIOD-WITH-FILTERS] No registrations found for period, periodId={}", periodId);
                return paginationService.paginate(Page.empty());
            }

            log.debug("[GET-STUDENT-REGISTRATION-BY-PERIOD-WITH-FILTERS] Found {} total registrations for period", allRegistrations.size());

            List<String> allStudentIds = allRegistrations.stream()
                    .map(StudentRegistration::getStudentId)
                    .toList();

            log.debug("[GET-STUDENT-REGISTRATION-BY-PERIOD-WITH-FILTERS] Fetching student data for {} students", allStudentIds.size());

            Map<String, FetcherUserByIdResponse> studentMap = new HashMap<>();
            for (String studentId : allStudentIds) {
                try {
                    FetcherUserByIdResponse student = userGrpcClientStudentServiceBlockingStub
                            .fetcherUserById(FetcherUserByIdRequest.newBuilder()
                                    .setId(studentId)
                                    .build());
                    studentMap.put(studentId, student);
                } catch (Exception e) {
                    log.warn("[GET-STUDENT-REGISTRATION-BY-PERIOD-WITH-FILTERS] Failed to fetch student data for studentId={}", studentId);
                }
            }

            log.debug("[GET-STUDENT-REGISTRATION-BY-PERIOD-WITH-FILTERS] Successfully fetched data for {} students", studentMap.size());

            List<StudentRegistration> filteredRegistrations = allRegistrations.stream()
                    .filter(registration -> {
                        FetcherUserByIdResponse student = studentMap.get(registration.getStudentId());
                        if (student == null) {
                            return false;
                        }

                        if (effectiveFacultyId != null && !effectiveFacultyId.isBlank()) {
                            if (!effectiveFacultyId.equals(student.getFacultyId())) {
                                return false;
                            }
                        }

                        if (studentRole != null && !studentRole.isBlank()) {
                            List<String> studentRoles = student.getRolesList();
                            return switch (studentRole.toUpperCase()) {
                                case "STUDENT_MASTER" -> studentRoles.contains("STUDENT_MASTER");
                                case "STUDENT_DOCTORAL" -> studentRoles.contains("STUDENT_DOCTORAL");
                                default -> true;
                            };
                        }

                        return true;
                    })
                    .collect(Collectors.toList());

            log.debug("[GET-STUDENT-REGISTRATION-BY-PERIOD-WITH-FILTERS] After filtering: {} registrations remain",
                    filteredRegistrations.size());

            int start = (int) pageable.getOffset();
            int end = Math.min(start + pageable.getPageSize(), filteredRegistrations.size());
            List<StudentRegistration> pageContent = filteredRegistrations.subList(start, end);

            log.debug("[GET-STUDENT-REGISTRATION-BY-PERIOD-WITH-FILTERS] Page content: {} registrations (start={}, end={})",
                    pageContent.size(), start, end);

            Page<StudentRegistration> artificialPage = new PageImpl<>(pageContent, pageable, filteredRegistrations.size());
            Page<StudentRegistrationByPeriodResponse> responsePage = artificialPage.map(registration ->
                    transformToRegistrationResponse(registration, studentMap));

            PaginationResponse<StudentRegistrationByPeriodResponse> response = paginationService.paginate(responsePage);

            log.info("[GET-STUDENT-REGISTRATION-BY-PERIOD-WITH-FILTERS] Successfully retrieved filtered registrations, totalElements={}, totalPages={}, currentPage={}",
                    response.getTotalElements(), response.getTotalPages(), response.getCurrentPage());

            return response;

        } catch (Exception e) {
            log.error("[GET-STUDENT-REGISTRATION-BY-PERIOD-WITH-FILTERS] Failed to retrieve registrations with filters, periodId={}, error={}",
                    periodId, e.getMessage());
            throw new RuntimeException("Không thể lấy danh sách đăng ký theo kỳ với bộ lọc", e);
        }
    }

    private StudentRegistrationByPeriodResponse transformToRegistrationResponse(
            StudentRegistration registration, Map<String, FetcherUserByIdResponse> studentMap) {

        log.info("[TRANSFORM] Transforming registration with id={} for studentId={}",
                registration.getId(), registration.getStudentId());

        FetcherUserByIdResponse student = studentMap.get(registration.getStudentId());
        if (student == null) {
            log.error("[TRANSFORM] Student data not found for registration: {}", registration.getId());
            throw new RuntimeException("Student data not found for registration: " + registration.getId());
        }

        log.info("[TRANSFORM] Processing student - Faculty ID: {}, Class Group ID: {}, Major ID: {}, Cohort ID: {}",
                student.getFacultyId(), student.getClassGroupId(), student.getMajorId(), student.getCohortId());

        String facultyName = facultyCache.computeIfAbsent(student.getFacultyId(),
                id -> {
                    log.info("[TRANSFORM] Fetching faculty data from repository for facultyId={}", id);
                    return facultyRepository.findById(id).orElse(null);
                }) != null
                ? facultyCache.get(student.getFacultyId()).getName()
                : "Unknown Faculty";

        String classGroupCode = classGroupCache.computeIfAbsent(student.getClassGroupId(),
                id -> {
                    log.info("[TRANSFORM] Fetching class group data from repository for classGroupId={}", id);
                    return classGroupRepository.findById(id).orElse(null);
                }) != null
                ? classGroupCache.get(student.getClassGroupId()).getCode()
                : "Unknown Class Group";

        String majorName = majorCache.computeIfAbsent(student.getMajorId(),
                id -> {
                    log.info("[TRANSFORM] Fetching major data from repository for majorId={}", id);
                    return majorRepository.findById(id).orElse(null);
                }) != null
                ? majorCache.get(student.getMajorId()).getName()
                : "Unknown Major";

        String cohortName = cohortCache.computeIfAbsent(student.getCohortId(),
                id -> {
                    log.info("[TRANSFORM] Fetching cohort data from repository for cohortId={}", id);
                    return cohortRepository.findById(id).orElse(null);
                }) != null
                ? cohortCache.get(student.getCohortId()).getName()
                : "Unknown Cohort";

        log.debug("[TRANSFORM] Resolved academic info - Faculty: {}, ClassGroup: {}, Major: {}, Cohort: {}",
                facultyName, classGroupCode, majorName, cohortName);

        StudentRegistrationByPeriodResponse.StudentInfo studentInfo =
                StudentRegistrationByPeriodResponse.StudentInfo.builder()
                        .id(student.getId())
                        .personCode(student.getUsername())
                        .fullName(student.getFullName())
                        .dateOfBirth(student.getDateOfBirth())
                        .classGroup(classGroupCode)
                        .gender(student.getGender())
                        .email(student.getEmail())
                        .facultyId(student.getFacultyId())
                        .facultyName(facultyName)
                        .majorName(majorName)
                        .cohortName(cohortName)
                        .build();

        StudentRegistrationByPeriodResponse.TopicInfo topicInfo = null;
        if (registration.getTopicId() != null) {
            log.debug("[TRANSFORM] Fetching topic data for topicId={}", registration.getTopicId());
            Topic topic = topicRepository.findById(registration.getTopicId()).orElse(null);
            if (topic != null) {
                topicInfo = StudentRegistrationByPeriodResponse.TopicInfo.builder()
                        .id(topic.getId())
                        .title(topic.getTitle())
                        .titleEn(topic.getTitleEn())
                        .status(topic.getStatus() != null ? AssignmentStatus.valueOf(topic.getStatus().name()) : null)
                        .build();
                log.debug("[TRANSFORM] Successfully created topic info for topicId={}", topic.getId());
            } else {
                log.warn("[TRANSFORM] Topic not found for topicId={}", registration.getTopicId());
            }
        }

        List<StudentRegistrationByPeriodResponse.SupervisorInfo> supervisors = Collections.emptyList();
        if (registration.getSupervisorAssignmentIds() != null && !registration.getSupervisorAssignmentIds().isEmpty()) {
            log.debug("[TRANSFORM] Processing {} supervisor assignments", registration.getSupervisorAssignmentIds().size());

            supervisors = supervisorAssignmentRepository.findAllById(registration.getSupervisorAssignmentIds())
                    .stream()
                    .map(assignment -> {
                        try {
                            log.debug("[TRANSFORM] Fetching supervisor data for supervisorId={}", assignment.getSupervisorId());
                            FetcherUserByIdResponse supervisor = userGrpcClientStudentServiceBlockingStub
                                    .fetcherUserById(FetcherUserByIdRequest.newBuilder()
                                            .setId(assignment.getSupervisorId())
                                            .build());

                            log.debug("[TRANSFORM] Successfully fetched supervisor data for supervisorId={}", assignment.getSupervisorId());

                            return StudentRegistrationByPeriodResponse.SupervisorInfo.builder()
                                    .id(supervisor.getId())
                                    .personCode(supervisor.getUsername())
                                    .fullName(supervisor.getFullName())
                                    .email(supervisor.getEmail())
                                    .phoneNumber(supervisor.getPhoneNumber())
                                    .organization(supervisor.getOrganization())
                                    .mode(assignment.getMode())
                                    .status(assignment.getStatus())
                                    .masterStudentCount(supervisor.getMasterStudentCount())
                                    .doctoralStudentCount(supervisor.getDoctoralStudentCount())
                                    .degrees(supervisor.getDegreesList().stream()
                                            .map(AcademicDegree::valueOf)
                                            .collect(Collectors.toList()))
                                    .build();
                        } catch (Exception e) {
                            log.warn("[TRANSFORM] Failed to fetch supervisor data for supervisorId={}, error={}",
                                    assignment.getSupervisorId(), e.getMessage());
                            return null;
                        }
                    })
                    .filter(Objects::nonNull)
                    .collect(Collectors.toList());

            log.debug("[TRANSFORM] Successfully processed {} supervisors out of {} assignments",
                    supervisors.size(), registration.getSupervisorAssignmentIds().size());
        }

        StudentRegistrationByPeriodResponse response = StudentRegistrationByPeriodResponse.builder()
                .id(registration.getId())
                .registrationStatus(registration.getRegistrationStatus())
                .assignedDate(registration.getAssignedDate())
                .endedDate(registration.getEndedDate())
                .student(studentInfo)
                .topic(topicInfo)
                .supervisors(supervisors)
                .build();

        log.debug("[TRANSFORM] Successfully transformed registration with id={}", registration.getId());
        return response;
    }
}