package vn.fit.iuh.thesis_service.services.registration;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.fit.iuh.thesis_service.constants.enums.AssignmentStatus;
import vn.fit.iuh.thesis_service.domain.registration.StudentRegistration;
import vn.fit.iuh.thesis_service.dtos.request.registration.StudentRegistrationCreateRequest;
import vn.fit.iuh.thesis_service.dtos.response.common.PaginationResponse;
import vn.fit.iuh.thesis_service.dtos.response.registration.StudentRegistrationInstructorDetailResponse;
import vn.fit.iuh.thesis_service.dtos.response.registration.StudentRegistrationResponse;
import vn.fit.iuh.thesis_service.dtos.response.registration.StudentTimelineOverviewResponse;
import vn.fit.iuh.thesis_service.dtos.response.registration.StudentWithAssignmentsResponse;
import vn.fit.iuh.thesis_service.exceptions.DuplicateResourceException;
import vn.fit.iuh.thesis_service.exceptions.ResourceNotFoundException;
import vn.fit.iuh.thesis_service.mappers.registration.StudentRegistrationMapper;
import vn.fit.iuh.thesis_service.repositories.registration.StudentRegistrationRepository;
import vn.fit.iuh.thesis_service.repositories.registration.InstructorRegistrationPeriodRepository;
import vn.fit.iuh.thesis_service.domain.registration.InstructorRegistrationPeriod;
import vn.fit.iuh.thesis_service.services.PaginationService;
import vn.fit.iuh.thesis_service.services.UserTransformationService;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class StudentRegistrationServiceImpl implements StudentRegistrationService {
    private final StudentRegistrationRepository studentRegistrationRepository;
    private final StudentRegistrationMapper studentRegistrationMapper;
    private final UserTransformationService transformationService;
    private final PaginationService paginationService;
    private final InstructorRegistrationPeriodRepository instructorRegistrationPeriodRepository;

    @Override
    @Transactional
    public StudentRegistrationResponse create(StudentRegistrationCreateRequest request) {
        log.info("[CREATE] studentId={}, topicId={}", request.getStudentId(), request.getTopicId());

        validateNoDuplicateRegistration(request.getStudentId(), request.getTopicId());

        StudentRegistration entity = studentRegistrationMapper.toEntity(request);
        StudentRegistration savedEntity = studentRegistrationRepository.save(entity);
        StudentRegistrationResponse response = studentRegistrationMapper.toResponse(savedEntity);

        log.info("[CREATE] Created successfully, registrationId={}", response.getId());
        return response;
    }

    @Override
    @Transactional
    public StudentRegistrationResponse update(String id, StudentRegistrationCreateRequest request) {
        log.info("[UPDATE] registrationId={}, studentId={}, topicId={}", id, request.getStudentId(), request.getTopicId());

        StudentRegistration entity = studentRegistrationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Student Registration", "id", id));

        validateNoDuplicateRegistrationForUpdate(id, request.getStudentId(), request.getTopicId());

        entity.setRegistrationPeriodId(request.getRegistrationPeriodId());
        entity.setStudentId(request.getStudentId());
        entity.setTopicId(request.getTopicId());
        entity.setInstructorAssignmentIds(request.getInstructorAssignmentIds());
        entity.setThesisWorkDirection(request.getThesisWorkDirection());
        entity.setAssignedDate(request.getAssignedDate());
        entity.setEndedDate(request.getEndedDate());
        entity.setStatus(request.getStatus());
        
        StudentRegistration savedEntity = studentRegistrationRepository.save(entity);
        StudentRegistrationResponse response = studentRegistrationMapper.toResponse(savedEntity);

        log.info("[UPDATE] Updated successfully, registrationId={}", response.getId());
        return response;
    }

    @Override
    @Transactional
    public void delete(String id) {
        log.info("[DELETE] registrationId={}", id);

        if (!studentRegistrationRepository.existsById(id)) {
            log.warn("[DELETE] Registration not found, registrationId={}", id);
            throw new ResourceNotFoundException("Student Registration", "id", id);
        }

        studentRegistrationRepository.deleteById(id);
        log.info("[DELETE] Deleted successfully, registrationId={}", id);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<StudentRegistrationInstructorDetailResponse> getStudentDetail(String studentId) {
        log.info("[OVERVIEW] studentId={}", studentId);

        StudentRegistration registration = studentRegistrationRepository
                .findTopByStudentIdOrderByAssignedDateDesc(studentId)
                .orElse(null);

        if (registration == null) {
            log.info("[OVERVIEW] No registration found, studentId={}", studentId);
            return Optional.empty();
        }

        StudentRegistrationInstructorDetailResponse transformed = transformationService
                .buildStudentRegistrationResponse(registration);
        log.info("[OVERVIEW] Found overview, studentId={}", studentId);
        return Optional.of(transformed);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<StudentRegistrationInstructorDetailResponse> getStudentDetailWithFullHistory(String studentId) {
        log.info("[OVERVIEW-FULL-HISTORY] studentId={}", studentId);

        StudentRegistration registration = studentRegistrationRepository
                .findTopByStudentIdOrderByAssignedDateDesc(studentId)
                .orElse(null);

        if (registration == null) {
            log.info("[OVERVIEW-FULL-HISTORY] No registration found, studentId={}", studentId);
            return Optional.empty();
        }

        StudentRegistrationInstructorDetailResponse transformed = transformationService
                .buildStudentRegistrationResponseWithFullHistory(registration);
        log.info("[OVERVIEW-FULL-HISTORY] Found overview with full history, studentId={}", studentId);
        return Optional.of(transformed);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<StudentTimelineOverviewResponse> getStudentTimelineOverview(String studentId) {
        log.info("[OVERVIEW-TIMELINE] studentId={}", studentId);

        StudentRegistration registration = studentRegistrationRepository
                .findTopByStudentIdOrderByAssignedDateDesc(studentId)
                .orElse(null);

        if (registration == null) {
            log.info("[OVERVIEW-TIMELINE] No registration found, studentId={}", studentId);
            return Optional.empty();
        }

        StudentTimelineOverviewResponse response =
                transformationService.buildStudentTimelineOverviewResponse(registration);

        if (response == null) {
            log.warn("[OVERVIEW-TIMELINE] Unable to build timeline overview, studentId={}", studentId);
            return Optional.empty();
        }

        log.info("[OVERVIEW-TIMELINE] Found timeline overview, studentId={}", studentId);
        return Optional.of(response);
    }

    @Override
    @Transactional(readOnly = true)
    public PaginationResponse<StudentRegistrationInstructorDetailResponse> getStudentRegistrationByPeriod(
            String periodId,
            int page,
            int pageSize) {

        try {
            if (periodId == null || periodId.isBlank()) {
                return paginationService.paginate(Collections.emptyList(), page, pageSize);
            }

            List<StudentRegistration> allRegistrations = studentRegistrationRepository.findByRegistrationPeriodId(periodId);

            if (allRegistrations.isEmpty()) {
                return paginationService.paginate(Collections.emptyList(), page, pageSize);
            }

            log.debug("[FILTERED] Processing {} registrations", allRegistrations.size());

            List<StudentRegistrationInstructorDetailResponse> transformedRegistrations = allRegistrations.stream()
                    .map(transformationService::buildStudentRegistrationResponse)
                    .collect(Collectors.toList());

            return paginationService.paginate(transformedRegistrations, page, pageSize);

        } catch (Exception e) {
            throw new RuntimeException("Không thể lấy danh sách đăng ký theo kỳ với bộ lọc", e);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public StudentRegistrationResponse findById(String id) {
        log.info("[FIND-BY-ID] registrationId={}", id);

        StudentRegistrationResponse response = studentRegistrationRepository.findById(id)
                .map(studentRegistrationMapper::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException("Student Registration", "id", id));

        log.debug("[FIND-BY-ID] Found registration, registrationId={}", id);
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

    
    
    
    private void validateNoDuplicateRegistration(String studentId, String topicId) {
        boolean exists = studentRegistrationRepository.existsByStudentIdAndTopicId(studentId, topicId);
        if (exists) {
            log.warn("[CREATE] Duplicate registration attempt, studentId={}, topicId={}", studentId, topicId);
            throw new DuplicateResourceException(
                    String.format("Sinh viên %s đã đăng ký đề tài %s", studentId, topicId));
        }
    }
    
    private void validateNoDuplicateRegistrationForUpdate(String id, String studentId, String topicId) {
        boolean exists = studentRegistrationRepository.existsByStudentIdAndTopicIdAndIdNot(studentId, topicId, id);
        if (exists) {
            log.warn("[UPDATE] Update would create duplicate, registrationId={}, studentId={}, topicId={}", id, studentId, topicId);
            throw new DuplicateResourceException(
                    String.format("Sinh viên %s đã đăng ký đề tài %s", studentId, topicId));
        }
    }

    @Override
    @Transactional
    public void addInstructorAssignmentToStudent(String studentId, String assignmentId, String registrationPeriodId) {
        addInstructorAssignmentToStudent(studentId, assignmentId, registrationPeriodId, null);
    }

    @Override
    @Transactional
    public void addInstructorAssignmentToStudent(String studentId, String assignmentId, String registrationPeriodId, String thesisWorkDirection) {
        log.info("[ADD-INSTRUCTOR-ASSIGNMENT] studentId={}, assignmentId={}, periodId={}, thesisWorkDirection={}", 
                studentId, assignmentId, registrationPeriodId, thesisWorkDirection != null ? "provided" : "null");

        List<StudentRegistration> registrations = studentRegistrationRepository.findByStudentId(studentId);
        
        StudentRegistration registration;
        boolean isNewRegistration = false;
        
        if (registrations.isEmpty()) {
            log.info("[ADD-INSTRUCTOR-ASSIGNMENT] No registration found, creating new one for studentId={}", studentId);
            registration = StudentRegistration.builder()
                    .studentId(studentId)
                    .registrationPeriodId(registrationPeriodId)
                    .instructorAssignmentIds(new ArrayList<>())
                    .thesisWorkDirection(thesisWorkDirection)
                    .status(AssignmentStatus.PENDING)
                    .build();
            isNewRegistration = true;
        } else {
            registration = registrations.get(0);
            
            if (registration.getInstructorAssignmentIds() == null) {
                log.debug("[ADD-INSTRUCTOR-ASSIGNMENT] Initializing null instructorAssignmentIds list for studentId={}", studentId);
                registration.setInstructorAssignmentIds(new ArrayList<>());
            }
            
            // Update thesisWorkDirection if provided and not already set
            if (thesisWorkDirection != null && !thesisWorkDirection.trim().isEmpty()) {
                if (registration.getThesisWorkDirection() == null || registration.getThesisWorkDirection().trim().isEmpty()) {
                    registration.setThesisWorkDirection(thesisWorkDirection);
                    log.debug("[ADD-INSTRUCTOR-ASSIGNMENT] Setting thesisWorkDirection for studentId={}", studentId);
                }
            }
        }
        
        if (!registration.getInstructorAssignmentIds().contains(assignmentId)) {
            boolean isFirstAssignment = registration.getInstructorAssignmentIds().isEmpty();
            
            registration.getInstructorAssignmentIds().add(assignmentId);
            log.debug("[ADD-INSTRUCTOR-ASSIGNMENT] Adding assignmentId={} to list, totalCount={}", 
                    assignmentId, registration.getInstructorAssignmentIds().size());
            StudentRegistration savedRegistration = studentRegistrationRepository.save(registration);
            
            if (isFirstAssignment && savedRegistration.getRegistrationPeriodId() != null) {
                try {
                    Optional<InstructorRegistrationPeriod> periodOpt = instructorRegistrationPeriodRepository
                            .findById(savedRegistration.getRegistrationPeriodId());
                    
                    if (periodOpt.isPresent()) {
                        InstructorRegistrationPeriod period = periodOpt.get();
                        if (period.getStudentIds() == null) {
                            period.setStudentIds(new ArrayList<>());
                        }
                        
                        if (!period.getStudentIds().contains(studentId)) {
                            period.getStudentIds().add(studentId);
                            instructorRegistrationPeriodRepository.save(period);
                            log.info("[ADD-INSTRUCTOR-ASSIGNMENT] Added studentId to period, periodId={}, studentId={}", 
                                    period.getId(), studentId);
                        }
                    }
                } catch (Exception e) {
                    log.warn("[ADD-INSTRUCTOR-ASSIGNMENT] Failed to add student to period, studentId={}, error={}", 
                            studentId, e.getMessage());
                }
            }
            
            log.info("[ADD-INSTRUCTOR-ASSIGNMENT] Added assignment to registration, studentId={}, assignmentId={}, isNew={}, totalAssignments={}", 
                    studentId, assignmentId, isNewRegistration, registration.getInstructorAssignmentIds().size());
        } else {
            log.debug("[ADD-INSTRUCTOR-ASSIGNMENT] Assignment already exists in registration, studentId={}, assignmentId={}", 
                    studentId, assignmentId);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public PaginationResponse<StudentWithAssignmentsResponse> getStudentsWithAssignmentsByCohortAndMajor(
            String cohortId,
            String majorId,
            int page,
            int pageSize) {
        log.info("[GET-STUDENTS-WITH-ASSIGNMENTS] cohortId={}, majorId={}, page={}, pageSize={}", 
                cohortId, majorId, page, pageSize);

        List<String> studentIds = transformationService.getStudentIdsByCohortAndMajor(cohortId, majorId);
        
        if (studentIds.isEmpty()) {
            log.info("[GET-STUDENTS-WITH-ASSIGNMENTS] No students found for cohortId={}, majorId={}", cohortId, majorId);
            return paginationService.paginate(Collections.emptyList(), page, pageSize);
        }

        log.info("[GET-STUDENTS-WITH-ASSIGNMENTS] Found {} students", studentIds.size());

        List<StudentWithAssignmentsResponse> responses = studentIds.stream()
                .map(studentId -> transformationService.buildStudentWithAssignmentsOnly(studentId))
                .filter(Objects::nonNull)
                .collect(Collectors.toList());

        log.info("[GET-STUDENTS-WITH-ASSIGNMENTS] Built {} responses", responses.size());
        return paginationService.paginate(responses, page, pageSize);
    }

    @Override
    @Transactional(readOnly = true)
    public PaginationResponse<StudentWithAssignmentsResponse> getStudentsWithAssignmentsByCohortAndMajorWithKeyword(
            String cohortId,
            String majorId,
            String keyword,
            int page,
            int pageSize) {
        log.info("[GET-STUDENTS-WITH-ASSIGNMENTS-KEYWORD] cohortId={}, majorId={}, keyword={}, page={}, pageSize={}", 
                cohortId, majorId, keyword, page, pageSize);

        List<String> studentIds = transformationService.getStudentIdsByCohortAndMajor(cohortId, majorId);
        
        if (studentIds.isEmpty()) {
            log.info("[GET-STUDENTS-WITH-ASSIGNMENTS-KEYWORD] No students found for cohortId={}, majorId={}", cohortId, majorId);
            return paginationService.paginate(Collections.emptyList(), page, pageSize);
        }

        log.info("[GET-STUDENTS-WITH-ASSIGNMENTS-KEYWORD] Found {} students before filtering", studentIds.size());

        List<StudentWithAssignmentsResponse> allResponses = studentIds.stream()
                .map(studentId -> transformationService.buildStudentWithAssignmentsOnly(studentId))
                .filter(Objects::nonNull)
                .collect(Collectors.toList());

        List<StudentWithAssignmentsResponse> filteredResponses = allResponses;
        
        if (keyword != null && !keyword.trim().isEmpty()) {
            String searchKeyword = keyword.trim().toLowerCase();
            filteredResponses = allResponses.stream()
                    .filter(response -> {
                        if (response.getStudent() == null) return false;
                        
                        String fullName = response.getStudent().getFullName();
                        String personCode = response.getStudent().getPersonCode();
                        
                        boolean matchesFullName = fullName != null && fullName.toLowerCase().contains(searchKeyword);
                        boolean matchesPersonCode = personCode != null && personCode.toLowerCase().contains(searchKeyword);
                        
                        return matchesFullName || matchesPersonCode;
                    })
                    .collect(Collectors.toList());
            
            log.info("[GET-STUDENTS-WITH-ASSIGNMENTS-KEYWORD] Filtered to {} students matching keyword '{}'", 
                    filteredResponses.size(), keyword);
        }

        return paginationService.paginate(filteredResponses, page, pageSize);
    }

    @Override
    @Transactional
    public void markStudentsAsOfficial(List<String> studentIds, LocalDate assignedDate) {
        log.info("[MARK-STUDENTS-OFFICIAL] Marking {} students as OFFICIAL with assignedDate={}", 
                studentIds.size(), assignedDate);
        
        if (studentIds == null || studentIds.isEmpty()) {
            log.warn("[MARK-STUDENTS-OFFICIAL] No students provided");
            return;
        }
        
        int updatedCount = 0;
        for (String studentId : studentIds) {
            try {
                List<StudentRegistration> registrations = studentRegistrationRepository.findByStudentId(studentId);
                
                if (registrations.isEmpty()) {
                    log.debug("[MARK-STUDENTS-OFFICIAL] No registration found for studentId={}", studentId);
                    continue;
                }
                
                // Update the most recent registration
                StudentRegistration registration = registrations.get(0);
                registration.setStatus(AssignmentStatus.OFFICIAL);
                registration.setAssignedDate(assignedDate);
                studentRegistrationRepository.save(registration);
                updatedCount++;
                
                log.debug("[MARK-STUDENTS-OFFICIAL] Updated registration for studentId={}, registrationId={}", 
                        studentId, registration.getId());
                
            } catch (Exception e) {
                log.error("[MARK-STUDENTS-OFFICIAL] Error updating studentId={}, error={}", 
                        studentId, e.getMessage());
            }
        }
        
        log.info("[MARK-STUDENTS-OFFICIAL] Successfully updated {} out of {} students", 
                updatedCount, studentIds.size());
    }

    @Override
    @Transactional
    public void markStudentsAsEnded(List<String> studentIds, LocalDate endedDate) {
        log.info("[MARK-STUDENTS-ENDED] Marking {} students as ENDED with endedDate={}", 
                studentIds.size(), endedDate);
        
        if (studentIds == null || studentIds.isEmpty()) {
            log.warn("[MARK-STUDENTS-ENDED] No students provided");
            return;
        }
        
        int updatedCount = 0;
        for (String studentId : studentIds) {
            try {
                List<StudentRegistration> registrations = studentRegistrationRepository.findByStudentId(studentId);
                
                if (registrations.isEmpty()) {
                    log.debug("[MARK-STUDENTS-ENDED] No registration found for studentId={}", studentId);
                    continue;
                }
                
                // Update all registrations (or just the most recent one)
                for (StudentRegistration registration : registrations) {
                    if (registration.getStatus() == AssignmentStatus.OFFICIAL || 
                        registration.getStatus() == AssignmentStatus.APPROVED) {
                        registration.setStatus(AssignmentStatus.ENDED);
                        registration.setEndedDate(endedDate);
                        studentRegistrationRepository.save(registration);
                        updatedCount++;
                        
                        log.debug("[MARK-STUDENTS-ENDED] Updated registration for studentId={}, registrationId={}", 
                                studentId, registration.getId());
                    }
                }
                
            } catch (Exception e) {
                log.error("[MARK-STUDENTS-ENDED] Error updating studentId={}, error={}", 
                        studentId, e.getMessage());
            }
        }
        
        log.info("[MARK-STUDENTS-ENDED] Successfully updated {} registrations for {} students", 
                updatedCount, studentIds.size());
    }

    @Override
    @Transactional
    public void assignTopicToStudent(String studentId, String topicId) {
        log.info("[ASSIGN-TOPIC] studentId={}, topicId={}", studentId, topicId);
        
        List<StudentRegistration> registrations = studentRegistrationRepository.findByStudentId(studentId);
        
        if (registrations.isEmpty()) {
            log.warn("[ASSIGN-TOPIC] No registration found for studentId={}", studentId);
            throw new ResourceNotFoundException("Student Registration", "studentId", studentId);
        }
        
        StudentRegistration registration = registrations.get(0);
        
        if (topicId.equals(registration.getTopicId())) {
            log.info("[ASSIGN-TOPIC] Topic already assigned, studentId={}, topicId={}", studentId, topicId);
            return;
        }
        
        registration.setTopicId(topicId);
        studentRegistrationRepository.save(registration);
        
        log.info("[ASSIGN-TOPIC] Successfully assigned topic to student, studentId={}, topicId={}, registrationId={}", 
                studentId, topicId, registration.getId());
    }

    @Override
    @Transactional
    public void updateThesisWorkDirection(String studentId, String thesisWorkDirection) {
        log.info("[UPDATE-THESIS-WORK-DIRECTION] studentId={}, thesisWorkDirection={}", 
                studentId, thesisWorkDirection != null ? "provided" : "null");
        
        List<StudentRegistration> registrations = studentRegistrationRepository.findByStudentId(studentId);
        
        if (registrations.isEmpty()) {
            log.warn("[UPDATE-THESIS-WORK-DIRECTION] No registration found for studentId={}", studentId);
            throw new ResourceNotFoundException("Student Registration", "studentId", studentId);
        }
        
        StudentRegistration registration = registrations.get(0);
        registration.setThesisWorkDirection(thesisWorkDirection);
        studentRegistrationRepository.save(registration);
        
        log.info("[UPDATE-THESIS-WORK-DIRECTION] Successfully updated thesisWorkDirection for studentId={}, registrationId={}", 
                studentId, registration.getId());
    }
    
}