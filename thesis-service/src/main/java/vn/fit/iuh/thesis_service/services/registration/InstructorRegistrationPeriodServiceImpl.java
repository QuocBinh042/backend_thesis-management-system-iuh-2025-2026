package vn.fit.iuh.thesis_service.services.registration;

import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import vn.fit.iuh.thesis_service.domain.registration.InstructorRegistrationPeriod;
import vn.fit.iuh.thesis_service.domain.registration.InstructorAssignment;
import vn.fit.iuh.thesis_service.domain.registration.StudentRegistration;
import vn.fit.iuh.thesis_service.dtos.request.registration.InstructorAppendInstructorsToPeriodRequest;
import vn.fit.iuh.thesis_service.dtos.request.registration.InstructorRegistrationPeriodCreateRequest;
import vn.fit.iuh.thesis_service.dtos.request.registration.InstructorRegistrationPeriodUpdateRequest;
import vn.fit.iuh.thesis_service.dtos.request.registration.InstructorRemoveInstructorsToPeriodRequest;
import vn.fit.iuh.thesis_service.dtos.request.registration.InstructorAppendStudentsToPeriodRequest;
import vn.fit.iuh.thesis_service.dtos.request.registration.InstructorRemoveStudentsFromPeriodRequest;
import vn.fit.iuh.thesis_service.dtos.response.common.PaginationResponse;
import vn.fit.iuh.thesis_service.dtos.response.registration.*;
import vn.fit.iuh.thesis_service.dtos.response.registration.InstructorAssignmentPeriodResponse;
import vn.fit.iuh.thesis_service.dtos.response.registration.StudentInstructorApprovalResponse;
import vn.fit.iuh.thesis_service.dtos.response.user.InstructorInfoResponse;
import vn.fit.iuh.thesis_service.dtos.response.user.StudentInfoResponse;
import vn.fit.iuh.thesis_service.dtos.response.registration.StudentRegistrationInstructorDetailResponse;
import vn.fit.iuh.thesis_service.dtos.response.registration.InstructorDetailAssignmentResponse;
import vn.fit.iuh.thesis_service.exceptions.ConflictException;
import vn.fit.iuh.thesis_service.exceptions.NotFoundException;
import vn.fit.iuh.thesis_service.exceptions.ResourceNotFoundException;
import vn.fit.iuh.thesis_service.exceptions.RegistrationPeriodClosedException;
import vn.fit.iuh.thesis_service.mappers.registration.InstructorRegistrationPeriodMapper;
import vn.fit.iuh.thesis_service.repositories.registration.InstructorRegistrationPeriodRepository;
import vn.fit.iuh.thesis_service.repositories.registration.InstructorAssignmentRepository;
import vn.fit.iuh.thesis_service.repositories.registration.StudentRegistrationRepository;
import vn.fit.iuh.thesis_service.services.UserTransformationService;
import vn.fit.iuh.thesis_service.services.PaginationService;
import vn.fit.iuh.thesis_service.services.kafka.NotificationKafkaProducer;

import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file InstructorRegistrationPeriodServiceImpl.java
 * @date 6/27/2025 5:16 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */

@Service
@RequiredArgsConstructor
@Log4j2
public class InstructorRegistrationPeriodServiceImpl implements InstructorRegistrationPeriodService {
    private final InstructorRegistrationPeriodRepository instructorRegistrationPeriodRepository;
    private final InstructorRegistrationPeriodMapper instructorRegistrationPeriodMapper;
    private final InstructorAssignmentRepository instructorAssignmentRepository;
    private final StudentRegistrationRepository studentRegistrationRepository;
    private final UserTransformationService transformationService;
    private final PaginationService paginationService;
    private final NotificationKafkaProducer notificationKafkaProducer;

    @Override
    public InstructorRegistrationPeriodCreateResponse create(InstructorRegistrationPeriodCreateRequest request) {
        log.info("[CREATE-PERIOD] Creating period: {}", request.getName());
        Instant startDate = request.getStartDate();
        Instant endDate = request.getEndDate();
        
        validateDateRange(startDate, endDate);
        
        boolean hasOverlap;
        if (request.getMasterTrack() != null) {
            hasOverlap = instructorRegistrationPeriodRepository
                    .existsByMajorIdAndCohortIdAndMasterTrackAndEnabledTrueAndStartDateLessThanAndEndDateGreaterThan(
                            request.getMajorId(), request.getCohortId(), request.getMasterTrack(), 
                            endDate, startDate);
        } else {
            hasOverlap = instructorRegistrationPeriodRepository
                    .existsByMajorIdAndCohortIdAndEnabledTrueAndStartDateLessThanAndEndDateGreaterThan(
                            request.getMajorId(), request.getCohortId(), endDate, startDate);
        }
        
        if (hasOverlap) {
            throw new ConflictException("Đã có đợt trong khoảng thời gian này");
        }
        
        InstructorRegistrationPeriod newInstructorPeriod = instructorRegistrationPeriodMapper.toEntity(request);
        InstructorRegistrationPeriod createdInstructorPeriod = instructorRegistrationPeriodRepository.save(newInstructorPeriod);
        log.info("[CREATE-PERIOD] Created successfully: {}", createdInstructorPeriod.getId());
        
        try {
            notificationKafkaProducer.sendRegistrationPeriodCreated(
                    createdInstructorPeriod.getId(),
                    createdInstructorPeriod.getName(),
                    createdInstructorPeriod.getMajorId(),
                    createdInstructorPeriod.getCohortId(),
                    createdInstructorPeriod.getMasterTrack() != null ? createdInstructorPeriod.getMasterTrack().name() : null,
                    createdInstructorPeriod.getStartDate(),
                    createdInstructorPeriod.getEndDate(),
                    createdInstructorPeriod.getStudentIds(),
                    createdInstructorPeriod.getInstructorIds(),
                    null
            );
            log.info("[CREATE-PERIOD] Notification sent for period: {}", createdInstructorPeriod.getId());
        } catch (Exception e) {
            log.error("[CREATE-PERIOD] Failed to send notification for period: {}", createdInstructorPeriod.getId(), e);
        }
        
        return instructorRegistrationPeriodMapper.toResponseCreate(createdInstructorPeriod);
    }

    @Override
    public InstructorRegistrationPeriodUpdateResponse update(String id, InstructorRegistrationPeriodUpdateRequest request) {
        log.info("[UPDATE-PERIOD] Updating period: {}", id);

        InstructorRegistrationPeriod instructorPeriodToUpdate = instructorRegistrationPeriodRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Không tìm thấy kỳ đợt đăng ký nào: " + id));
        if (!instructorPeriodToUpdate.getEnabled()) {
            log.warn("[UPDATE-PERIOD] Period already disabled: {}", id);
            throw new RegistrationPeriodClosedException("Không thể cập nhật khi đợt đăng ký đã bị vô hiệu hóa.");
        }
        instructorRegistrationPeriodMapper.updateEntity(instructorPeriodToUpdate, request);
        
        if (instructorPeriodToUpdate.getStartDate() != null && instructorPeriodToUpdate.getEndDate() != null) {
            validateDateRange(instructorPeriodToUpdate.getStartDate(), instructorPeriodToUpdate.getEndDate());
            
            // Check for overlapping enabled periods (excluding current period)
            boolean hasOverlap;
            if (instructorPeriodToUpdate.getMasterTrack() != null) {
                hasOverlap = instructorRegistrationPeriodRepository
                        .existsByMajorIdAndCohortIdAndMasterTrackAndEnabledTrueAndStartDateLessThanAndEndDateGreaterThanAndIdNot(
                                instructorPeriodToUpdate.getMajorId(), instructorPeriodToUpdate.getCohortId(), 
                                instructorPeriodToUpdate.getMasterTrack(), instructorPeriodToUpdate.getEndDate(), 
                                instructorPeriodToUpdate.getStartDate(), id);
            } else {
                hasOverlap = instructorRegistrationPeriodRepository
                        .existsByMajorIdAndCohortIdAndEnabledTrueAndStartDateLessThanAndEndDateGreaterThanAndIdNot(
                                instructorPeriodToUpdate.getMajorId(), instructorPeriodToUpdate.getCohortId(), 
                                instructorPeriodToUpdate.getEndDate(), instructorPeriodToUpdate.getStartDate(), id);
            }
            
            if (hasOverlap) {
                throw new ConflictException("Đã có đợt trong khoảng thời gian này");
            }
        }

        InstructorRegistrationPeriod updatedInstructorPeriod = instructorRegistrationPeriodRepository.save(instructorPeriodToUpdate);
        log.info("[UPDATE-PERIOD] Updated successfully: {}", id);
        return instructorRegistrationPeriodMapper.toResponseUpdate(updatedInstructorPeriod);
    }

    @Override
    public PaginationResponse<InstructorRegistrationPeriodResponse> findByMajorAndCohort(int page, int pageSize, String sortBy, String sortDir, String majorId, String cohortId) {
        log.info("[FIND-BY-MAJOR-AND-COHORT] majorId={}, cohortId={}, page={}", majorId, cohortId, page);

        Sort.Direction direction = "desc".equalsIgnoreCase(sortDir) ? Sort.Direction.DESC : Sort.Direction.ASC;
        Pageable pageable = PageRequest.of(page - 1, pageSize, Sort.by(direction, sortBy));

        Page<InstructorRegistrationPeriod> instructorPeriodsPage = instructorRegistrationPeriodRepository.findByMajorIdAndCohortId(majorId, cohortId, pageable);

        Page<InstructorRegistrationPeriodResponse> responsePage = instructorPeriodsPage.map(instructorRegistrationPeriodMapper::toResponse);
        PaginationResponse<InstructorRegistrationPeriodResponse> paginatedInstructorPeriods = paginationService.paginate(responsePage);

        log.info("[FIND-BY-MAJOR-AND-COHORT] Found {} periods", paginatedInstructorPeriods.getTotalElements());
        return paginatedInstructorPeriods;
    }

    @Override
    public List<InstructorRegistrationPeriodSelectOptionsResponse> findSelectOptionsByMajorAndCohort(String majorId, String cohortId) {
        log.info("[FIND-SELECT-OPTIONS] majorId={}, cohortId={}", majorId, cohortId);

        List<InstructorRegistrationPeriod> instructorPeriods = instructorRegistrationPeriodRepository
                .findByMajorIdAndCohortId(majorId, cohortId);

        instructorPeriods.sort(Comparator.comparing(InstructorRegistrationPeriod::getCreatedAt,
                Comparator.nullsLast(Comparator.naturalOrder())).reversed());

        return instructorPeriods.stream()
                .map(instructorPeriod -> new InstructorRegistrationPeriodSelectOptionsResponse(instructorPeriod.getId(), instructorPeriod.getName()))
                .toList();
    }

    @Override
    public List<String> getStudentsByPeriodId(String periodId) {
        InstructorRegistrationPeriod instructorPeriod = instructorRegistrationPeriodRepository.findById(periodId)
                .orElseThrow(() -> new NotFoundException("Không tìm thấy đợt đăng ký giảng viên với ID: " + periodId));
        List<String> studentIds = instructorPeriod.getStudentIds();
        return studentIds != null ? studentIds : Collections.emptyList();
    }

    @Override
    public PaginationResponse<StudentRegistrationInstructorDetailResponse> getStudentDetailsByPeriodId(String periodId, int page, int pageSize) {
        log.info("[GET-STUDENT-DETAILS] Getting student details for instructor period id={}, page={}, pageSize={}", periodId, page, pageSize);

        InstructorRegistrationPeriod period = instructorRegistrationPeriodRepository.findById(periodId)
                .orElseThrow(() -> new ResourceNotFoundException("InstructorRegistrationPeriod", "id", periodId));

        List<String> studentIds = period.getStudentIds();
        if (studentIds == null || studentIds.isEmpty()) {
            log.info("[GET-STUDENT-DETAILS] No student IDs found in instructor period id={}", periodId);
            return paginationService.paginate(Collections.emptyList(), page, pageSize);
        }

        log.info("[GET-STUDENT-DETAILS] Found {} student IDs in instructor period id={}", studentIds.size(), periodId);

        List<StudentRegistration> registrations = studentRegistrationRepository.findByStudentIdIn(studentIds);

        if (registrations.isEmpty()) {
            log.info("[GET-STUDENT-DETAILS] No registrations found for student IDs in instructor period id={}", periodId);
            return paginationService.paginate(Collections.emptyList(), page, pageSize);
        }

        log.info("[GET-STUDENT-DETAILS] Found {} registrations for student IDs in instructor period id={}", registrations.size(), periodId);

        List<StudentRegistrationInstructorDetailResponse> studentDetails = registrations.stream()
                .map(transformationService::buildStudentRegistrationResponse)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());

        log.info("[GET-STUDENT-DETAILS] Retrieved {} student details for instructor period id={}", studentDetails.size(), periodId);
        return paginationService.paginate(studentDetails, page, pageSize);
    }

    @Override
    public PaginationResponse<StudentRegistrationInstructorDetailResponse> getStudentAssignmentsByPeriodId(
            String periodId, int page, int pageSize) {
        log.info("[GET-STUDENT-ASSIGNMENTS] Getting student assignments for instructor period id={}, page={}, pageSize={}",
                periodId, page, pageSize);

        InstructorRegistrationPeriod period = instructorRegistrationPeriodRepository.findById(periodId)
                .orElseThrow(() -> new ResourceNotFoundException("InstructorRegistrationPeriod", "id", periodId));

        List<String> studentIds = period.getStudentIds();
        if (studentIds == null || studentIds.isEmpty()) {
            log.info("[GET-STUDENT-ASSIGNMENTS] No student IDs found in instructor period id={}", periodId);
            return paginationService.paginate(Collections.emptyList(), page, pageSize);
        }

        List<InstructorAssignment> allAssignments = instructorAssignmentRepository.findByStudentIdIn(studentIds);

        if (allAssignments.isEmpty()) {
            log.info("[GET-STUDENT-ASSIGNMENTS] No assignments found for students in period id={}", periodId);
            return paginationService.paginate(Collections.emptyList(), page, pageSize);
        }

        Map<String, List<InstructorAssignment>> assignmentsByStudent = allAssignments.stream()
                .collect(Collectors.groupingBy(InstructorAssignment::getStudentId));

        List<StudentRegistrationInstructorDetailResponse> studentDetails = assignmentsByStudent.entrySet().stream()
                .map(entry -> {
                    String studentId = entry.getKey();
                    List<InstructorAssignment> studentAssignments = entry.getValue();

                    StudentInfoResponse studentInfo = transformationService.getStudentInfoById(studentId);
                    if (studentInfo == null) {
                        log.warn("[GET-STUDENT-ASSIGNMENTS] Student info not found for studentId={}", studentId);
                        return null;
                    }

                    List<InstructorDetailAssignmentResponse> instructorDetails = studentAssignments.stream()
                            .map(assignment -> {
                                InstructorInfoResponse instructorInfo = transformationService
                                        .getInstructorInfoById(assignment.getInstructorId());
                                if (instructorInfo == null) {
                                    return null;
                                }
                                return InstructorDetailAssignmentResponse.builder()
                                        .instructor(instructorInfo)
                                        .mode(assignment.getMode())
                                        .status(assignment.getStatus())
                                        .histories(assignment.getHistories())
                                        .build();
                            })
                            .filter(Objects::nonNull)
                            .collect(Collectors.toList());

                    return StudentRegistrationInstructorDetailResponse.builder()
                            .id(studentId)
                            .registrationId(periodId)
                            .student(studentInfo)
                            .instructorDetailAssignments(instructorDetails)
                            .topic(null)
                            .thesisWorkDirection(null) // Will be set from StudentRegistration if needed
                            .assignedDate(null)
                            .endedDate(null)
                            .status(null)
                            .build();
                })
                .filter(Objects::nonNull)
                .collect(Collectors.toList());

        log.info("[GET-STUDENT-ASSIGNMENTS] Retrieved {} student assignments for instructor period id={}",
                studentDetails.size(), periodId);
        return paginationService.paginate(studentDetails, page, pageSize);
    }

    @Override
    public void appendStudentsToPeriod(String periodId, InstructorAppendStudentsToPeriodRequest request) {
        InstructorRegistrationPeriod instructorPeriod = instructorRegistrationPeriodRepository.findById(periodId)
                .orElseThrow(() -> new NotFoundException("Không tìm thấy kỳ đợt đăng ký nào: " + periodId));

        List<String> studentIdsToAdd = request.getStudentIds();
        if (studentIdsToAdd != null && !studentIdsToAdd.isEmpty()) {
            if (instructorPeriod.getStudentIds() == null) {
                instructorPeriod.setStudentIds(new ArrayList<>());
            }
            Set<String> currentStudentIds = new HashSet<>(instructorPeriod.getStudentIds());
            currentStudentIds.addAll(studentIdsToAdd);
            instructorPeriod.setStudentIds(new ArrayList<>(currentStudentIds));
            instructorRegistrationPeriodRepository.save(instructorPeriod);
        }
    }

    @Override
    public void removeStudentsFromPeriod(String periodId, InstructorRemoveStudentsFromPeriodRequest request) {
        InstructorRegistrationPeriod instructorPeriod = instructorRegistrationPeriodRepository.findById(periodId)
                .orElseThrow(() -> new NotFoundException("Không tìm thấy kỳ đợt đăng ký nào: " + periodId));

        List<String> studentIdsToRemove = request.getStudentIds();
        if (studentIdsToRemove != null && !studentIdsToRemove.isEmpty() && instructorPeriod.getStudentIds() != null) {
            instructorPeriod.getStudentIds().removeAll(studentIdsToRemove);
            instructorRegistrationPeriodRepository.save(instructorPeriod);
        }
    }

    @Override
    public InstructorAssignmentPeriodResponse findById(String id, int page, int size) {
        log.info("[FIND-BY-ID] periodId={}, page={}", id, page);
        InstructorRegistrationPeriod instructorPeriod = instructorRegistrationPeriodRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Không tìm thấy kỳ đăng ký người hướng dẫn với ID: " + id));
        return buildInstructorAssignmentResponse(instructorPeriod, page, size, "[FIND-BY-ID]");
    }

    @Override
    public InstructorAssignmentPeriodResponse getLatestActivePeriodByMajorAndCohort(String majorId, String cohortId) {
        log.info("[GET-LATEST-ACTIVE] majorId={}, cohortId={}", majorId, cohortId);
        InstructorRegistrationPeriod latestActivePeriod = instructorRegistrationPeriodRepository
                .findFirstByMajorIdAndCohortIdAndEnabledTrueAndEndDateAfterOrderByStartDateDescCreatedAtDesc(majorId, cohortId, Instant.now())
                .orElse(null);
        
        if (latestActivePeriod == null) {
            log.info("[GET-LATEST-ACTIVE] No active period found");
            return null;
        }
        
        return buildInstructorAssignmentResponse(latestActivePeriod, 1, 10, "[GET-LATEST-ACTIVE]");
    }

    private InstructorAssignmentPeriodResponse buildInstructorAssignmentResponse(InstructorRegistrationPeriod instructorPeriod, int page, int size, String logPrefix) {
        List<String> instructorIds = instructorPeriod.getInstructorIds();
        List<InstructorInfoResponse> instructorInfoResponses = new ArrayList<>();
        
        if (instructorIds != null && !instructorIds.isEmpty()) {
            instructorInfoResponses = instructorIds.stream()
                    .map(transformationService::getInstructorInfoById)
                    .filter(Objects::nonNull)
                    .toList();
        }
        
        PaginationResponse<InstructorInfoResponse> instructorPagination = paginationService.paginate(instructorInfoResponses, page, size);
        
        InstructorAssignmentPeriodResponse instructorAssignmentResponse = instructorRegistrationPeriodMapper.toAssignmentPeriodResponse(instructorPeriod);
        instructorAssignmentResponse.setInstructors(instructorPagination);
        
        log.info("{} Found {} instructors", logPrefix, instructorPagination.getTotalElements());
        return instructorAssignmentResponse;
    }


    
    @Override
    public void appendInstructorsToPeriod(String periodId, InstructorAppendInstructorsToPeriodRequest request) {
        log.info("[APPEND-INSTRUCTORS] periodId={}, count={}", periodId, request.getInstructorIds().size());

        InstructorRegistrationPeriod instructorPeriod = instructorRegistrationPeriodRepository.findById(periodId)
                .orElseThrow(() -> new NotFoundException("Không tìm thấy kỳ đợt đăng ký nào: " + periodId));

        List<String> instructorIdsToAdd = request.getInstructorIds();

        if (instructorPeriod.getInstructorIds() == null) {
            instructorPeriod.setInstructorIds(new ArrayList<>());
        }
        instructorPeriod.getInstructorIds().addAll(instructorIdsToAdd);
        instructorRegistrationPeriodRepository.save(instructorPeriod);
        log.info("[APPEND-INSTRUCTORS] Success: periodId={}, total={}", periodId, instructorPeriod.getInstructorIds().size());
    }

    @Override
    public void removeInstructorsFromPeriod(String periodId, InstructorRemoveInstructorsToPeriodRequest request) {
        log.info("[REMOVE-INSTRUCTORS] periodId={}, count={}", periodId, request.getInstructorIds() == null ? 0 : request.getInstructorIds().size());
        InstructorRegistrationPeriod instructorPeriod = instructorRegistrationPeriodRepository.findById(periodId)
                .orElseThrow(() -> new NotFoundException("Không tìm thấy kỳ đợt đăng ký nào: " + periodId));

        List<String> instructorIdsToRemove = request.getInstructorIds();
        if (instructorIdsToRemove != null && !instructorIdsToRemove.isEmpty()) {
            if (instructorPeriod.getInstructorIds() != null) {
                instructorPeriod.getInstructorIds().removeAll(instructorIdsToRemove);
                log.info("[REMOVE-INSTRUCTORS] Removed {} instructors", instructorIdsToRemove.size());
            }
        }

        instructorRegistrationPeriodRepository.save(instructorPeriod);
    }

    private void validateDateRange(Instant startDate, Instant endDate) {
        if (startDate == null || endDate == null || !endDate.isAfter(startDate)) {
            log.warn("[VALIDATION] invalid_date_range start={}, end={}", startDate, endDate);
            throw new IllegalArgumentException("Ngày kết thúc phải sau ngày bắt đầu");
        }
    }

    @Override
    public PaginationResponse<StudentInstructorApprovalResponse> getStudentInstructorApprovalsById(
            String id,
            int page,
            int pageSize,
            String search) {
        log.info("[GET-INSTRUCTOR-APPROVALS] Getting instructor approvals for periodId={}, page={}, pageSize={}, search={}", 
                id, page, pageSize, search);
        
        InstructorRegistrationPeriod period = instructorRegistrationPeriodRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("InstructorRegistrationPeriod", "id", id));

        List<String> studentIds = period.getStudentIds();
        if (studentIds == null || studentIds.isEmpty()) {
            log.info("[GET-INSTRUCTOR-APPROVALS] No student IDs found in period id={}", id);
            return paginationService.paginate(Collections.emptyList(), page, pageSize);
        }

        log.info("[GET-INSTRUCTOR-APPROVALS] Found {} student IDs in period id={}", studentIds.size(), id);

        List<StudentInstructorApprovalResponse> studentApprovals = studentIds.stream()
                .map(transformationService::buildStudentInstructorApprovalResponse)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());

        if (search != null && !search.trim().isEmpty()) {
            String q = search.trim().toLowerCase();
            studentApprovals = studentApprovals.stream()
                    .filter(s -> {
                        StudentInfoResponse student = s.getStudent();
                        return student != null && (
                            (student.getFullName() != null && student.getFullName().toLowerCase().contains(q)) ||
                            (student.getPersonCode() != null && student.getPersonCode().toLowerCase().contains(q))
                        );
                    })
                    .collect(Collectors.toList());
        }

        log.info("[GET-INSTRUCTOR-APPROVALS] Retrieved {} instructor approvals for period id={}", 
                studentApprovals.size(), id);
        
        return paginationService.paginate(studentApprovals, page, pageSize);
    }

    @Override
    public PaginationResponse<StudentTopicApprovalResponse> getStudentTopicApprovalsById(
            String id, int page, int pageSize, String search) {
        log.info("[GET-TOPIC-APPROVALS] Getting topic approvals for period id={}, page={}, pageSize={}, search={}",
                id, page, pageSize, search);
        
        InstructorRegistrationPeriod period = instructorRegistrationPeriodRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("InstructorRegistrationPeriod", "id", id));
        
        List<String> studentIds = period.getStudentIds();
        if (studentIds == null || studentIds.isEmpty()) {
            log.info("[GET-TOPIC-APPROVALS] No student IDs found in period id={}", id);
            return paginationService.paginate(Collections.emptyList(), page, pageSize);
        }
        
        log.info("[GET-TOPIC-APPROVALS] Found {} student IDs in period id={}", studentIds.size(), id);
        
        List<StudentRegistration> registrations = studentRegistrationRepository.findByStudentIdIn(studentIds);
        
        if (registrations.isEmpty()) {
            log.info("[GET-TOPIC-APPROVALS] No registrations found for period id={}", id);
            return paginationService.paginate(Collections.emptyList(), page, pageSize);
        }
        
        List<StudentTopicApprovalResponse> studentTopicApprovals = registrations.stream()
                .map(transformationService::buildStudentTopicApprovalResponse)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
        
        if (search != null && !search.trim().isEmpty()) {
            String searchLower = search.trim().toLowerCase();
            studentTopicApprovals = studentTopicApprovals.stream()
                    .filter(s -> {
                        boolean matchStudent = (s.getStudent() != null && s.getStudent().getFullName() != null 
                                && s.getStudent().getFullName().toLowerCase().contains(searchLower))
                                || (s.getStudent() != null && s.getStudent().getPersonCode() != null 
                                && s.getStudent().getPersonCode().toLowerCase().contains(searchLower));
                        
                        boolean matchTopic = s.getTopic() != null 
                                && ((s.getTopic().getTitle() != null && s.getTopic().getTitle().toLowerCase().contains(searchLower))
                                || (s.getTopic().getTitleEn() != null && s.getTopic().getTitleEn().toLowerCase().contains(searchLower)));
                        
                        return matchStudent || matchTopic;
                    })
                    .collect(Collectors.toList());
        }
        
        log.info("[GET-TOPIC-APPROVALS] Retrieved {} topic approvals for period id={}", 
                studentTopicApprovals.size(), id);
        
        return paginationService.paginate(studentTopicApprovals, page, pageSize);
    }

    @Override
    public PaginationResponse<StudentAssignTopicInstructorResponse> getStudentAssignTopicInstructorById(
            String id, int page, int pageSize, String search) {
        log.info("[GET-ASSIGN-TOPIC-INSTRUCTOR] Getting assign topic instructor for period id={}, page={}, pageSize={}, search={}",
                id, page, pageSize, search);
        
        InstructorRegistrationPeriod period = instructorRegistrationPeriodRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("InstructorRegistrationPeriod", "id", id));
        
        List<String> studentIds = period.getStudentIds();
        if (studentIds == null || studentIds.isEmpty()) {
            log.info("[GET-ASSIGN-TOPIC-INSTRUCTOR] No student IDs found in period id={}", id);
            return paginationService.paginate(Collections.emptyList(), page, pageSize);
        }
        
        log.info("[GET-ASSIGN-TOPIC-INSTRUCTOR] Found {} student IDs in period id={}", studentIds.size(), id);
        
        List<StudentRegistration> registrations = studentRegistrationRepository.findByStudentIdIn(studentIds);
        
        if (registrations.isEmpty()) {
            log.info("[GET-ASSIGN-TOPIC-INSTRUCTOR] No registrations found for period id={}", id);
            return paginationService.paginate(Collections.emptyList(), page, pageSize);
        }
        
        // Filter only students who have passed (have decisionId)
        List<StudentRegistration> passedRegistrations = registrations.stream()
                .filter(reg -> reg.getDecisionId() != null && !reg.getDecisionId().isEmpty())
                .collect(Collectors.toList());
        
        log.info("[GET-ASSIGN-TOPIC-INSTRUCTOR] Found {} passed students (with decisionId) out of {} total registrations",
                passedRegistrations.size(), registrations.size());
        
        List<StudentAssignTopicInstructorResponse> studentAssignResponses = passedRegistrations.stream()
                .map(transformationService::buildStudentAssignTopicInstructorResponse)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
        
        if (search != null && !search.trim().isEmpty()) {
            String searchLower = search.trim().toLowerCase();
            studentAssignResponses = studentAssignResponses.stream()
                    .filter(s -> {
                        boolean matchStudent = (s.getStudent() != null && s.getStudent().getFullName() != null 
                                && s.getStudent().getFullName().toLowerCase().contains(searchLower))
                                || (s.getStudent() != null && s.getStudent().getPersonCode() != null 
                                && s.getStudent().getPersonCode().toLowerCase().contains(searchLower));
                        
                        boolean matchTopic = s.getTopic() != null 
                                && ((s.getTopic().getTitle() != null && s.getTopic().getTitle().toLowerCase().contains(searchLower))
                                || (s.getTopic().getTitleEn() != null && s.getTopic().getTitleEn().toLowerCase().contains(searchLower)));
                        
                        return matchStudent || matchTopic;
                    })
                    .collect(Collectors.toList());
        }
        
        log.info("[GET-ASSIGN-TOPIC-INSTRUCTOR] Retrieved {} assign responses for period id={}", 
                studentAssignResponses.size(), id);
        
        return paginationService.paginate(studentAssignResponses, page, pageSize);
    }

}