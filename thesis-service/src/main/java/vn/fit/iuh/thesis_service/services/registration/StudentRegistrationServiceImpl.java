package vn.fit.iuh.thesis_service.services.registration;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.devh.boot.grpc.client.inject.GrpcClient;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.fit.iuh.thesis_service.constants.enums.AcademicDegree;
import vn.fit.iuh.thesis_service.constants.enums.AssignmentStatus;
import vn.fit.iuh.thesis_service.constants.enums.TopicStatus;
import vn.fit.iuh.thesis_service.domain.academic.ClassGroup;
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
import vn.fit.iuh.thesis_service.repositories.academic.FacultyRepository;
import vn.fit.iuh.thesis_service.repositories.academic.MajorRepository;
import vn.fit.iuh.thesis_service.repositories.academic.TopicRepository;
import vn.fit.iuh.thesis_service.repositories.registration.StudentRegistrationRepository;
import vn.fit.iuh.thesis_service.repositories.registration.SupervisorAssignmentRepository;
import vn.fit.iuh.thesis_service.services.PaginationService;
import vn.iuh.grpc.FetcherUserByIdRequest;
import vn.iuh.grpc.FetcherUserByIdResponse;
import vn.iuh.grpc.StudentServiceGrpc;

import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file StudentRegistrationServiceImpl.java
 * @date 8/4/2025 10:54 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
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
    private final SupervisorAssignmentRepository supervisorAssignmentRepository;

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

        Topic topic = null;
        if (reg.getTopicId() != null) {
            topic = topicRepository.findById(reg.getTopicId()).orElse(null);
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

        List<StudentRegistrationOverviewResponse.SupervisorInfo> supervisors =
                supervisorAssignmentRepository
                        .findAllById(reg.getSupervisorAssignmentIds())
                        .stream()
                        .map(asg -> {
                            FetcherUserByIdResponse sup = userGrpcClientStudentServiceBlockingStub
                                    .fetcherUserById(
                                            FetcherUserByIdRequest.newBuilder()
                                                    .setId(asg.getSupervisorId())
                                                    .build()
                                    );
                            return StudentRegistrationOverviewResponse.SupervisorInfo.builder()
                                    .id(sup.getId())
                                    .fullName(sup.getFullName())
                                    .email(sup.getEmail())
                                    .mode(asg.getMode())
                                    .organization(sup.getOrganization())
//                                    .degrees(sup.getDegrees())
                                    .status(asg.getStatus())
                                    .build();
                        })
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

        log.debug("[UPDATE-STUDENT-REGISTRATION] Found existing registration, registrationId={}, currentStudentId={}",
                id, entity.getStudentId());

        // Check for duplicate if student or topic is being changed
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

        log.debug("[FIND-STUDENT-REGISTRATION-BY-ID] Found student registration, registrationId={}, studentId={}, topicId={}",
                response.getId(), response.getStudentId(), response.getTopicId());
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
                log.debug("[FIND-BY-TOPIC-ID] Found registrations for topic, topicId={}, count={}",
                        topicId, registrationPage.getTotalElements());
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

            Page<StudentRegistrationByPeriodResponse> responsePage = registrationPage.map(registration -> {
                FetcherUserByIdResponse student = userGrpcClientStudentServiceBlockingStub
                        .fetcherUserById(FetcherUserByIdRequest.newBuilder()
                                .setId(registration.getStudentId())
                                .build());
                log.info("Processing student - Faculty ID: {}, Class Group ID: {}, Major ID: {}",
                        student.getFacultyId(), student.getClassGroupId(), student.getMajorId());

                String facultyName = Optional.ofNullable(student.getFacultyId())
                        .flatMap(facultyRepository::findById)
                        .map(Faculty::getName)
                        .orElse("Unknown Faculty");

                String classGroupCode = Optional.ofNullable(student.getClassGroupId())
                        .flatMap(classGroupRepository::findById)
                        .map(ClassGroup::getCode)
                        .orElse("Unknown Class Group");

                String majorName = Optional.ofNullable(student.getMajorId())
                        .flatMap(majorRepository::findById)
                        .map(Major::getName)
                        .orElse("Unknown Major");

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
                                .build();
                // Fetch topic info
                StudentRegistrationByPeriodResponse.TopicInfo topicInfo = null;
                if (registration.getTopicId() != null) {
                    Topic topic = topicRepository.findById(registration.getTopicId()).orElse(null);
                    if (topic != null) {
                        topicInfo = StudentRegistrationByPeriodResponse.TopicInfo.builder()
                                .id(topic.getId())
                                .title(topic.getTitle())
                                .titleEn(topic.getTitleEn())
                                .status(topic.getStatus() != null ? AssignmentStatus.valueOf(topic.getStatus().name()): null)
                                .build();
                    }
                }

                // Fetch supervisor info
                List<StudentRegistrationByPeriodResponse.SupervisorInfo> supervisors =
                        supervisorAssignmentRepository.findAllById(registration.getSupervisorAssignmentIds())
                                .stream()
                                .map(assignment -> {
                                    FetcherUserByIdResponse supervisor = userGrpcClientStudentServiceBlockingStub
                                            .fetcherUserById(FetcherUserByIdRequest.newBuilder()
                                                    .setId(assignment.getSupervisorId())
                                                    .build());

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
                                                    .map(degree -> AcademicDegree.valueOf(degree))
                                                    .collect(Collectors.toList()))
                                            .build();
                                })
                                .collect(Collectors.toList());

                return StudentRegistrationByPeriodResponse.builder()
                        .id(registration.getId())
                        .registrationStatus(registration.getRegistrationStatus())
                        .assignedDate(registration.getAssignedDate())
                        .endedDate(registration.getEndedDate())
                        .student(studentInfo)
                        .topic(topicInfo)
                        .supervisors(supervisors)
                        .build();
            });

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


}