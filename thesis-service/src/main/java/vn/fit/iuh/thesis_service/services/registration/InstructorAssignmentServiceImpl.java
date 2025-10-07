package vn.fit.iuh.thesis_service.services.registration;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.devh.boot.grpc.client.inject.GrpcClient;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.fit.iuh.thesis_service.constants.enums.*;
import vn.fit.iuh.thesis_service.constants.enums.DegreeLevel;
import vn.fit.iuh.thesis_service.domain.registration.InstructorAssignment;
import vn.fit.iuh.thesis_service.domain.registration.AssignmentHistory;
import vn.fit.iuh.thesis_service.dtos.request.end.InstructorAssignmentCreateRequest;
import vn.fit.iuh.thesis_service.dtos.request.registration.BulkDecideSupervisorAssignmentByIdsRequest;
import vn.fit.iuh.thesis_service.dtos.request.end.InstructorAssignmentUpdateRequest;
import vn.fit.iuh.thesis_service.dtos.response.registration.ApprovalResultResponse;
import vn.fit.iuh.thesis_service.dtos.response.academic.PaginationResponse;
import vn.fit.iuh.thesis_service.dtos.response.registration.InstructorAssignmentResponse;
import vn.fit.iuh.thesis_service.dtos.response.registration.InstructorAssignmentInfoResponse;
import vn.fit.iuh.thesis_service.dtos.response.user.InstructorInfoResponse;
import vn.fit.iuh.thesis_service.dtos.response.user.StudentInfoResponse;
import vn.fit.iuh.thesis_service.exceptions.DuplicateResourceException;
import vn.fit.iuh.thesis_service.exceptions.ResourceNotFoundException;
import vn.fit.iuh.thesis_service.exceptions.ValidationException;
import vn.fit.iuh.thesis_service.mappers.registration.InstructorAssignmentMapper;
import vn.fit.iuh.thesis_service.repositories.academic.CohortRepository;
import vn.fit.iuh.thesis_service.repositories.academic.ProgramVersionRepository;
import vn.fit.iuh.thesis_service.repositories.registration.InstructorAssignmentRepository;
import vn.fit.iuh.thesis_service.services.PaginationService;
import vn.fit.iuh.thesis_service.services.academic.SupervisorConstraintService;
import vn.fit.iuh.thesis_service.services.UserTransformationService;
import vn.fit.iuh.thesis_service.utils.AcademicDegreeUtil;
import vn.fit.iuh.thesis_service.utils.GrpcUtil;
import vn.iuh.grpc.*;

import java.time.Instant;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class InstructorAssignmentServiceImpl implements InstructorAssignmentService {

    private final InstructorAssignmentRepository instructorAssignmentRepository;
    private final InstructorAssignmentMapper instructorAssignmentMapper;
    private final ProgramVersionRepository programVersionRepository;
    private final CohortRepository cohortRepository;
    private final PaginationService paginationService;
    private final SupervisorConstraintService supervisorConstraintService;
    private final UserTransformationService userTransformationService;
    private final GrpcUtil grpcUtil;
    @GrpcClient("identity-service")
    private StudentServiceGrpc.StudentServiceBlockingStub userGrpcClient;

    private static final Set<AssignmentStatus> ACTIVE_STATUSES = Set.of(
            AssignmentStatus.PENDING,
            AssignmentStatus.ASSIGNED,
            AssignmentStatus.APPROVED,
            AssignmentStatus.OFFICIAL
    );

    @Override
    @Transactional
    public InstructorAssignmentResponse create(InstructorAssignmentCreateRequest request) {
        log.info("[CREATE] studentId={}, supervisorId={}", request.getStudentId(), request.getSupervisorId());

        validateNoActiveAssignment(request.getStudentId(), request.getSupervisorId());
        
        var supervisorInfo = fetchUserById(request.getSupervisorId());
        var studentInfo = fetchUserById(request.getStudentId());
        
        validatePreApproval(request, studentInfo.getCohortId(), supervisorInfo);

        InstructorAssignment assignment = buildNewAssignment(request);
        InstructorAssignment savedAssignment = instructorAssignmentRepository.save(assignment);
        
        log.info("[CREATE] Created successfully, assignmentId={}", savedAssignment.getId());
        return instructorAssignmentMapper.toResponse(savedAssignment);
    }

    @Override
    @Transactional
    public void delete(String id) {
        log.info("[DELETE] assignmentId={}", id);

        if (!instructorAssignmentRepository.existsById(id)) {
            log.warn("[DELETE] Assignment not found, assignmentId={}", id);
            throw new ResourceNotFoundException("Supervisor assignment", "id", id);
        }

        instructorAssignmentRepository.deleteById(id);
        log.info("[DELETE] Deleted successfully, assignmentId={}", id);
    }

    @Override
    @Transactional(readOnly = true)
    public InstructorAssignmentResponse findById(String id) {
        log.info("[FIND-ASSIGNMENT-BY-ID] Finding supervisor assignment, assignmentId={}", id);

        InstructorAssignment assignment = instructorAssignmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Supervisor assignment", "id", id));

        log.debug("[FIND-ASSIGNMENT-BY-ID] Found assignment, assignmentId={}, status={}", id, assignment.getStatus());
        return instructorAssignmentMapper.toResponse(assignment);
    }

    @Override
    @Transactional(readOnly = true)
    public PaginationResponse<InstructorAssignmentResponse> findAll(int page, int pageSize) {
        log.info("[FIND-ALL-ASSIGNMENTS] Finding all supervisor assignments, page={}, pageSize={}", page, pageSize);

        Pageable pageable = paginationService.createPageable(page, pageSize);
        Page<InstructorAssignment> assignments =
                instructorAssignmentRepository.findAll(pageable);

        log.info("[FIND-ALL-ASSIGNMENTS] Found assignments, totalElements={}, currentPage={}, totalPages={}",
                assignments.getTotalElements(), assignments.getNumber() + 1, assignments.getTotalPages());

        return paginationService.paginate(
                assignments.map(instructorAssignmentMapper::toResponse)
        );
    }

    @Override
    @Transactional(readOnly = true)
    public List<InstructorAssignmentInfoResponse> findByStudentId(String studentId) {
        log.info("[FIND-BY-STUDENT] Finding supervisor assignments by student, studentId={}", studentId);

        List<InstructorAssignment> assignments =
                instructorAssignmentRepository.findByStudentId(studentId);

        if (assignments.isEmpty()) {
            log.info("[FIND-BY-STUDENT] No supervisor assignments found, studentId={}", studentId);
        } else {
            log.info("[FIND-BY-STUDENT] Found assignments, studentId={}, count={}", studentId, assignments.size());
        }

        return assignments.stream()
                .map(a -> mapToInfo(a, Role.SUPERVISOR))
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<InstructorAssignmentInfoResponse> findBySupervisorId(String supervisorId) {
        log.info("[FIND-BY-SUPERVISOR] Finding supervisor assignments by supervisor, supervisorId={}", supervisorId);

        List<InstructorAssignment> assignments =
                instructorAssignmentRepository.findBySupervisorId(supervisorId);

        if (assignments.isEmpty()) {
            log.info("[FIND-BY-SUPERVISOR] No supervisor assignments found, supervisorId={}", supervisorId);
        } else {
            log.info("[FIND-BY-SUPERVISOR] Found assignments, supervisorId={}, count={}", supervisorId, assignments.size());
        }

        return assignments.stream()
                .map(a -> mapToInfo(a, Role.STUDENT))
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public PaginationResponse<InstructorAssignmentInfoResponse> findByRegistrationPeriod(
            String registrationPeriodId,
            int page,
            int size) {

        log.info("[FIND-BY-PERIOD] Finding assignments by registration period, periodId={}, page={}, size={}",
                registrationPeriodId, page, size);

        Pageable pageable = paginationService.createPageable(page, size);
        Page<InstructorAssignment> assignments =
                instructorAssignmentRepository.findByRegistrationPeriod(
                        registrationPeriodId, pageable);

        Page<InstructorAssignmentInfoResponse> responsePage =
                assignments.map(a -> mapToInfo(a, Role.BOTH));

        log.info("[FIND-BY-PERIOD] Found assignments by period, periodId={}, totalElements={}, currentPage={}, totalPages={}",
                registrationPeriodId, responsePage.getTotalElements(), responsePage.getNumber() + 1, responsePage.getTotalPages());

        return paginationService.paginate(responsePage);
    }

    @Override
    @Transactional(readOnly = true)
    public List<InstructorAssignmentResponse> findByStudentIdAndSupervisorId(
            String studentId,
            String supervisorId) {

        log.info("[FIND-BY-PAIR] Finding assignments by student-supervisor pair, studentId={}, supervisorId={}",
                studentId, supervisorId);

        List<InstructorAssignment> assignments =
                instructorAssignmentRepository.findByStudentIdAndSupervisorId(
                        studentId, supervisorId);

        if (assignments.isEmpty()) {
            log.info("[FIND-BY-PAIR] No assignments found for pair, studentId={}, supervisorId={}",
                    studentId, supervisorId);
        } else {
            log.info("[FIND-BY-PAIR] Found assignments for pair, studentId={}, supervisorId={}, count={}",
                    studentId, supervisorId, assignments.size());
        }

        return assignments.stream()
                .map(instructorAssignmentMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public InstructorAssignmentResponse update(String id, InstructorAssignmentUpdateRequest request) {
        log.info("[UPDATE] assignmentId={}, status={}", id, request.getStatus());

        InstructorAssignment assignment = instructorAssignmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Supervisor assignment", "id", id));

        updateAssignmentFields(assignment, request);
        InstructorAssignment updatedAssignment = instructorAssignmentRepository.save(assignment);

        log.info("[UPDATE] Updated successfully, assignmentId={}", id);
        return instructorAssignmentMapper.toResponse(updatedAssignment);
    }

    @Override
    @Transactional
    public int bulkDecideByIds(BulkDecideSupervisorAssignmentByIdsRequest request) {
        log.info("[BULK-DECIDE] count={}, actorId={}", request.getIds().size(), request.getActorId());

        List<InstructorAssignment> assignments = instructorAssignmentRepository.findAllById(request.getIds());
        List<InstructorAssignment> updatedAssignments = assignments.stream()
                .filter(assignment -> assignment.getStatus() == AssignmentStatus.PENDING)
                .map(assignment -> processBulkDecision(assignment, request.getActorId(), request.getNote()))
                .filter(Objects::nonNull)
                .collect(Collectors.toList());

        if (!updatedAssignments.isEmpty()) {
            instructorAssignmentRepository.saveAll(updatedAssignments);
        }

        log.info("[BULK-DECIDE] Completed, processed={}", updatedAssignments.size());
        return updatedAssignments.size();
    }

    @Transactional(readOnly = true)
    public ApprovalResultResponse preApproveAssignment(
            InstructorAssignment assignment,
            String studentCohortId,
            FetcherUserByIdResponse supervisorInfo) {

        log.info("[PRE-APPROVE] Checking approval conditions, assignmentId={}, mode={}, supervisorId={}, cohortId={}",
                assignment.getId(), assignment.getMode(), assignment.getSupervisorId(), studentCohortId);

        var cohortOpt = cohortRepository.findById(studentCohortId);
        if (cohortOpt.isEmpty()) {
            log.warn("[PRE-APPROVE] Cohort not found, cohortId={}", studentCohortId);
            return ApprovalResultResponse.rejected("Không tìm thấy thông tin cohort");
        }

        var cohort = cohortOpt.get();
        
        if (cohort.getProgramVersionInfo() == null || cohort.getProgramVersionInfo().isEmpty()) {
            log.warn("[PRE-APPROVE] No program version info found for cohort, cohortId={}", cohort.getId());
            return ApprovalResultResponse.rejected("Không tìm thấy thông tin phiên bản chương trình cho cohort");
        }
        
        String programVersionId = cohort.getProgramVersionInfo().get(0).getProgramVersionId();
        log.debug("[PRE-APPROVE] Retrieved cohort info, cohortId={}, cohortName={}, programVersionId={}",
                cohort.getId(), cohort.getName(), programVersionId);

        var programVersionOpt = programVersionRepository.findById(programVersionId);
        if (programVersionOpt.isEmpty()) {
            log.warn("[PRE-APPROVE] Program version not found, programVersionId={}", programVersionId);
            return ApprovalResultResponse.rejected("Không tìm thấy thông tin chương trình");
        }

        var programVersion = programVersionOpt.get();
        log.debug("[PRE-APPROVE] Retrieved program version, programVersionId={}, name={}, degreeLevel={}, constraintId={}, allowExternal={}",
                programVersion.getId(), programVersion.getName(), programVersion.getDegreeLevel(),
                programVersion.getSupervisorConstraintId(),
                programVersion.getSupervisorAssignmentRule().getAllowExternalSupervisors());

        var supervisorConstraint = supervisorConstraintService.findById(programVersion.getSupervisorConstraintId());
        if (supervisorConstraint == null
                || supervisorConstraint.getMaxStudentsPerDegree() == null) {
            log.warn("[PRE-APPROVE] Missing supervisor constraint, programVersionId={}, constraintId={}",
                    programVersionId, programVersion.getSupervisorConstraintId());
            return ApprovalResultResponse.rejected("Không có thông tin ràng buộc supervisor");
        }

        log.debug("[PRE-APPROVE] Supervisor constraint loaded, maxStudentsPerDegree={}",
                supervisorConstraint.getMaxStudentsPerDegree());

        // Lấy rule phân công từ ProgramVersion
        var assignmentRule = programVersion.getSupervisorAssignmentRule();
        if (assignmentRule == null || assignmentRule.getMaxSupervisorsPerStudent() == null) {
            log.warn("[PRE-APPROVE] Missing assignment rule, programVersionId={}", programVersion.getId());
            return ApprovalResultResponse.rejected("Không có thông tin ràng buộc số lượng người hướng dẫn cho sinh viên");
        }

        log.debug("[PRE-APPROVE] Assignment rule loaded, maxSupervisorsPerStudent={}, minInternal={}, maxInternal={}, allowExternal={}",
                assignmentRule.getMaxSupervisorsPerStudent(),
                assignmentRule.getMinInternalSupervisors(),
                assignmentRule.getMaxInternalSupervisors(),
                assignmentRule.getAllowExternalSupervisors());

        int maxSupervisorsPerStudent = assignmentRule.getMaxSupervisorsPerStudent();

        List<InstructorAssignment> currentAssignments = instructorAssignmentRepository.findByStudentId(assignment.getStudentId());

        long activeCount = currentAssignments.stream()
                .filter(a -> a.getStatus() == AssignmentStatus.PENDING || a.getStatus() == AssignmentStatus.APPROVED)
                .count();

        log.debug("[PRE-APPROVE] Student assignment check, studentId={}, maxAllowed={}, currentActive={}",
                assignment.getStudentId(), maxSupervisorsPerStudent, activeCount);

        if (activeCount >= maxSupervisorsPerStudent) {
            log.warn("[PRE-APPROVE] Student exceeded max supervisors, studentId={}, activeCount={}, maxAllowed={}",
                    assignment.getStudentId(), activeCount, maxSupervisorsPerStudent);
            return ApprovalResultResponse.rejected(
                    String.format("Không thể đăng ký thêm người hướng dẫn. Số lượng tối đa cho phép là %d.", maxSupervisorsPerStudent)
            );
        }

        log.debug("[PRE-APPROVE] Supervisor degrees check, supervisorId={}, degrees={}",
                assignment.getSupervisorId(), supervisorInfo.getDegreesList());
        AcademicDegree supervisorDegree = AcademicDegreeUtil.getHighestDegree(supervisorInfo.getDegreesList());
        if (supervisorDegree == null) {
            log.warn("[PRE-APPROVE] Supervisor has no valid degree, assignmentId={}, supervisorId={}",
                    assignment.getId(), assignment.getSupervisorId());
            return ApprovalResultResponse.rejected("Supervisor không có degree hợp lệ");
        }

        log.debug("[PRE-APPROVE] Using supervisor degree for constraint check, degree={}", supervisorDegree);

        boolean isDoctoral = programVersion.getDegreeLevel() == DegreeLevel.DOCTORAL;
        Integer maxCount = supervisorConstraint.getMaxStudentsPerDegree().get(supervisorDegree);

        if (maxCount == null) {
            log.warn("[PRE-APPROVE] No max count for degree, assignmentId={}, degree={}, isDoctoral={}",
                    assignment.getId(), supervisorDegree, isDoctoral);
            return ApprovalResultResponse.rejected(
                    String.format("Không có giới hạn cho degree %s", supervisorDegree)
            );
        }

        double currentCount = isDoctoral
                ? supervisorInfo.getDoctoralStudentCount()
                : supervisorInfo.getMasterStudentCount();
        double addValue = isDoctoral
                ? GuidanceModeValue.fromGuidanceMode(assignment.getMode())
                : 1.0;

        log.info("[PRE-APPROVE] Supervisor capacity check, supervisorId={}, level={}, currentCount={}, addValue={}, maxCount={}, degree={}",
                assignment.getSupervisorId(), isDoctoral ? "DOCTORAL" : "MASTER", currentCount, addValue, maxCount, supervisorDegree);

        if ((currentCount + addValue) <= maxCount) {
            log.info("[PRE-APPROVE] Assignment approved - capacity available, assignmentId={}, totalAfter={}, maxAllowed={}",
                    assignment.getId(), (currentCount + addValue), maxCount);
            return ApprovalResultResponse.approved(addValue, isDoctoral);
        } else {
            log.info("[PRE-APPROVE] Assignment rejected - capacity exceeded, assignmentId={}, totalAfter={}, maxAllowed={}, degree={}",
                    assignment.getId(), (currentCount + addValue), maxCount, supervisorDegree);
            return ApprovalResultResponse.rejected(
                    String.format(
                            "Vượt quá giới hạn: %.1f/%d cho degree %s",
                            (currentCount + addValue),
                            maxCount,
                            supervisorDegree
                    )
            );
        }
    }

    @Override
    @Transactional
    public boolean decideAndUpdateStatus(
            String assignmentId,
            InstructorAssignmentUpdateRequest updateRequest) {

        log.info("[DECIDE-STATUS] Starting decision process, assignmentId={}, updatedBy={}",
                assignmentId, updateRequest.getUpdatedBy());

        InstructorAssignment assignment = instructorAssignmentRepository.findById(assignmentId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Supervisor assignment", "id", assignmentId
                ));

        log.debug("[DECIDE-STATUS] Retrieved assignment, assignmentId={}, currentStatus={}",
                assignmentId, assignment.getStatus());

        if (assignment.getStatus() != AssignmentStatus.PENDING) {
            log.warn("[DECIDE-STATUS] Cannot decide non-pending assignment, assignmentId={}, currentStatus={}",
                    assignmentId, assignment.getStatus());
            return false;
        }

        FetcherUserByIdResponse supervisorInfo = userGrpcClient.fetcherUserById(
                FetcherUserByIdRequest.newBuilder()
                        .setId(assignment.getSupervisorId())
                        .build()
        );
        log.debug("[DECIDE-STATUS] Retrieved supervisor info, supervisorId={}, name={}",
                supervisorInfo.getId(), supervisorInfo.getFullName());

        FetcherUserByIdResponse studentInfo = userGrpcClient.fetcherUserById(
                FetcherUserByIdRequest.newBuilder()
                        .setId(assignment.getStudentId())
                        .build()
        );
        String cohortId = studentInfo.getCohortId();
        log.debug("[DECIDE-STATUS] Retrieved student info, studentId={}, name={}, cohortId={}",
                studentInfo.getId(), studentInfo.getFullName(), cohortId);

        ApprovalResultResponse approvalResult =
                preApproveAssignment(assignment, cohortId, supervisorInfo);
        boolean canApprove = approvalResult.isApproved();

        log.info("[DECIDE-STATUS] Pre-approval result, assignmentId={}, canApprove={}, reason={}",
                assignmentId, canApprove, approvalResult.getReason());

        InstructorAssignmentUpdateRequest req = new InstructorAssignmentUpdateRequest();
        req.setStatus(canApprove ? AssignmentStatus.APPROVED : AssignmentStatus.REJECTED);
        req.setMode(
                updateRequest.getMode() != null
                        ? updateRequest.getMode()
                        : assignment.getMode()
        );
        req.setUpdatedBy(updateRequest.getUpdatedBy());
        if (!canApprove) {
            String reason = approvalResult.getReason();
            if (reason == null || reason.isBlank()) {
                reason = "Từ chối: Người hướng dẫn đã hết slot hướng dẫn cho bậc đào tạo này.";
            } else if (!reason.contains("Từ chối") && !reason.contains("Không")) {
                reason = "Từ chối: " + reason;
            }
            req.setNote(reason);
        } else {
            req.setNote(updateRequest.getNote());
        }

        update(assignmentId, req);

        if (canApprove) {
            grpcUtil.incrementSupervisorStudentCount(
                    assignment.getSupervisorId(),
                    approvalResult.getAddValue(),
                    approvalResult.isDoctoral()
            );
            log.info("[DECIDE-STATUS] Incremented supervisor count, supervisorId={}, addValue={}, isDoctoral={}",
                    assignment.getSupervisorId(), approvalResult.getAddValue(), approvalResult.isDoctoral());
        }

        log.info("[DECIDE-STATUS] Decision process completed, assignmentId={}, finalStatus={}",
                assignmentId, req.getStatus());
        return canApprove;
    }


    private InstructorAssignmentInfoResponse mapToInfo(
            InstructorAssignment assignment,
            Role role) {

        StudentInfoResponse studentInfo = null;
        InstructorInfoResponse instructorInfo = null;

        if (role == Role.STUDENT || role == Role.BOTH) {
            studentInfo = userTransformationService.getStudentInfoById(assignment.getStudentId());
        }

        if (role == Role.SUPERVISOR || role == Role.BOTH) {
            instructorInfo = userTransformationService.getInstructorInfoById(assignment.getSupervisorId());
        }

        return new InstructorAssignmentInfoResponse(
                assignment.getId(),
                studentInfo,
                instructorInfo,
                assignment.getMode(),
                assignment.getStatus(),
                assignment.getHistories()
        );
    }

    // ==================== HELPER METHODS ====================
    
    private void validateNoActiveAssignment(String studentId, String supervisorId) {
        List<InstructorAssignment> existingAssignments = instructorAssignmentRepository
                .findByStudentIdAndSupervisorId(studentId, supervisorId);

        boolean hasActiveAssignment = existingAssignments.stream()
                .anyMatch(assignment -> ACTIVE_STATUSES.contains(assignment.getStatus()));

        if (hasActiveAssignment) {
            log.warn("[CREATE] Active assignment exists, studentId={}, supervisorId={}", studentId, supervisorId);
            throw new DuplicateResourceException("Cặp sinh viên và người hướng dẫn đã có đăng ký đang hoạt động");
        }
    }
    
    private FetcherUserByIdResponse fetchUserById(String userId) {
        return userGrpcClient.fetcherUserById(
                FetcherUserByIdRequest.newBuilder().setId(userId).build()
        );
    }
    
    private void validatePreApproval(InstructorAssignmentCreateRequest request, String cohortId, FetcherUserByIdResponse supervisorInfo) {
        InstructorAssignment temp = new InstructorAssignment();
        temp.setMode(request.getMode());
        temp.setStudentId(request.getStudentId());

        var approvalResult = preApproveAssignment(temp, cohortId, supervisorInfo);
        if (!approvalResult.isApproved()) {
            String reason = formatRejectionReason(approvalResult.getReason());
            log.warn("[CREATE] Pre-approval failed, studentId={}, supervisorId={}, reason={}",
                    request.getStudentId(), request.getSupervisorId(), reason);
            throw new ValidationException(reason);
        }
    }
    
    private String formatRejectionReason(String reason) {
        if (reason == null || reason.isBlank()) {
            return "Không đủ điều kiện để đăng ký: Người hướng dẫn đã hết slot hướng dẫn cho bậc đào tạo này.";
        }
        if (!reason.contains("Không") && !reason.contains("Từ chối")) {
            return "Không đủ điều kiện để đăng ký: " + reason;
        }
        return reason;
    }
    
    private InstructorAssignment buildNewAssignment(InstructorAssignmentCreateRequest request) {
        InstructorAssignment assignment = instructorAssignmentMapper.toEntity(request);
        
        AssignmentHistory history = new AssignmentHistory();
        history.setAction(ActionType.CREATED);
        history.setActorId(request.getStudentId());
        history.setNote("Đăng ký mới");
        history.setCreatedAt(Instant.now());
        assignment.getHistories().add(history);
        
        return assignment;
    }
    
    private InstructorAssignment processBulkDecision(InstructorAssignment assignment, String actorId, String note) {
        try {
            FetcherUserByIdResponse supervisorInfo = fetchUserById(assignment.getSupervisorId());
            FetcherUserByIdResponse studentInfo = fetchUserById(assignment.getStudentId());
            
            ApprovalResultResponse approvalResult = preApproveAssignment(assignment, studentInfo.getCohortId(), supervisorInfo);
            boolean isApproved = approvalResult.isApproved();
            
            updateAssignmentStatusAndHistory(assignment, isApproved, actorId, note, approvalResult.getReason());
            
            if (isApproved) {
                grpcUtil.incrementSupervisorStudentCount(assignment.getSupervisorId(), 
                        approvalResult.getAddValue(), approvalResult.isDoctoral());
            }
            
            return assignment;
        } catch (Exception e) {
            log.error("[BULK-DECIDE] Failed to process assignment, assignmentId={}, error={}", 
                    assignment.getId(), e.getMessage());
            return null;
        }
    }
    
    private void updateAssignmentStatusAndHistory(InstructorAssignment assignment, boolean isApproved, 
            String actorId, String note, String rejectionReason) {
        assignment.setStatus(isApproved ? AssignmentStatus.APPROVED : AssignmentStatus.REJECTED);
        addHistoryToAssignment(assignment, isApproved ? ActionType.APPROVED : ActionType.REJECTED, 
                actorId, isApproved ? note : formatBulkRejectionReason(rejectionReason));
    }
    
    private void addHistoryToAssignment(InstructorAssignment assignment, ActionType action, String actorId, String note) {
        AssignmentHistory history = new AssignmentHistory();
        history.setAction(action);
        history.setActorId(actorId);
        history.setNote(note);
        history.setCreatedAt(Instant.now());
        assignment.getHistories().add(history);
    }
    
    private String formatBulkRejectionReason(String reason) {
        if (reason == null || reason.isBlank()) {
            return "Từ chối: Người hướng dẫn đã hết slot hướng dẫn cho bậc đào tạo này.";
        }
        if (!reason.contains("Từ chối") && !reason.contains("Không")) {
            return "Từ chối: " + reason;
        }
        return reason;
    }
    
    private void updateAssignmentFields(InstructorAssignment assignment, InstructorAssignmentUpdateRequest request) {
        if (assignment.getStatus() != request.getStatus()) {
            ActionType action = switch (request.getStatus()) {
                case APPROVED -> ActionType.APPROVED;
                case REJECTED -> ActionType.REJECTED;
                case ENDED -> ActionType.ENDED;
                default -> ActionType.CREATED;
            };
            addHistoryToAssignment(assignment, action, request.getUpdatedBy(), request.getNote());
        }

        instructorAssignmentMapper.updateEntityFromUpdateRequest(assignment, request);
    }

    private enum Role {STUDENT, SUPERVISOR, BOTH}
}