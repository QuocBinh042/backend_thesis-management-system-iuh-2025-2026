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
import vn.fit.iuh.thesis_service.dtos.request.registration.InstructorAssignmentCreateRequest;
import vn.fit.iuh.thesis_service.dtos.request.registration.BulkDecideInstructorAssignmentByIdsRequest;
import vn.fit.iuh.thesis_service.dtos.request.registration.InstructorAssignmentUpdateRequest;
import vn.fit.iuh.thesis_service.dtos.response.registration.ApprovalResultResponse;
import vn.fit.iuh.thesis_service.dtos.response.common.PaginationResponse;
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
import vn.fit.iuh.thesis_service.services.academic.InstructorConstraintService;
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
    private final InstructorConstraintService instructorConstraintService;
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
        log.info("[CREATE] studentId={}, instructorId={}", request.getStudentId(), request.getInstructorId());

        validateNoActiveAssignment(request.getStudentId(), request.getInstructorId());
        
        var instructorInfo = fetchUserById(request.getInstructorId());
        var studentInfo = fetchUserById(request.getStudentId());
        
        validatePreApproval(request, studentInfo.getCohortId(), instructorInfo);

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
            throw new ResourceNotFoundException("Instructor assignment", "id", id);
        }

        instructorAssignmentRepository.deleteById(id);
        log.info("[DELETE] Deleted successfully, assignmentId={}", id);
    }

    @Override
    @Transactional(readOnly = true)
    public InstructorAssignmentResponse findById(String id) {
        log.info("[FIND-ASSIGNMENT-BY-ID] Finding instructor assignment, assignmentId={}", id);

        InstructorAssignment assignment = instructorAssignmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Instructor assignment", "id", id));

        log.debug("[FIND-ASSIGNMENT-BY-ID] Found assignment, assignmentId={}, status={}", id, assignment.getStatus());
        return instructorAssignmentMapper.toResponse(assignment);
    }

    @Override
    @Transactional(readOnly = true)
    public PaginationResponse<InstructorAssignmentResponse> findAll(int page, int pageSize) {
        log.info("[FIND-ALL-ASSIGNMENTS] Finding all instructor assignments, page={}, pageSize={}", page, pageSize);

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
        log.info("[FIND-BY-STUDENT] Finding instructor assignments by student, studentId={}", studentId);

        List<InstructorAssignment> assignments =
                instructorAssignmentRepository.findByStudentId(studentId);

        if (assignments.isEmpty()) {
            log.info("[FIND-BY-STUDENT] No instructor assignments found, studentId={}", studentId);
        } else {
            log.info("[FIND-BY-STUDENT] Found assignments, studentId={}, count={}", studentId, assignments.size());
        }

        return assignments.stream()
                .map(a -> mapToInfo(a, Role.INSTRUCTOR))
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<InstructorAssignmentInfoResponse> findByInstructorId(String instructorId) {
        log.info("[FIND-BY-INSTRUCTOR] Finding instructor assignments by instructor, instructorId={}", instructorId);

        List<InstructorAssignment> assignments =
                instructorAssignmentRepository.findByInstructorId(instructorId);

        if (assignments.isEmpty()) {
            log.info("[FIND-BY-INSTRUCTOR] No instructor assignments found, instructorId={}", instructorId);
        } else {
            log.info("[FIND-BY-INSTRUCTOR] Found assignments, instructorId={}, count={}", instructorId, assignments.size());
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
    public List<InstructorAssignmentResponse> findByStudentIdAndInstructorId(
            String studentId,
            String instructorId) {

        log.info("[FIND-BY-PAIR] Finding assignments by student-instructor pair, studentId={}, instructorId={}",
                studentId, instructorId);

        List<InstructorAssignment> assignments =
                instructorAssignmentRepository.findByStudentIdAndInstructorId(
                        studentId, instructorId);

        if (assignments.isEmpty()) {
            log.info("[FIND-BY-PAIR] No assignments found for pair, studentId={}, instructorId={}",
                    studentId, instructorId);
        } else {
            log.info("[FIND-BY-PAIR] Found assignments for pair, studentId={}, instructorId={}, count={}",
                    studentId, instructorId, assignments.size());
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
                .orElseThrow(() -> new ResourceNotFoundException("Instructor assignment", "id", id));

        updateAssignmentFields(assignment, request);
        InstructorAssignment updatedAssignment = instructorAssignmentRepository.save(assignment);

        log.info("[UPDATE] Updated successfully, assignmentId={}", id);
        return instructorAssignmentMapper.toResponse(updatedAssignment);
    }

    @Override
    @Transactional
    public int bulkDecideByIds(BulkDecideInstructorAssignmentByIdsRequest request) {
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
            FetcherUserByIdResponse instructorInfo) {

        log.info("[PRE-APPROVE] Checking approval conditions, assignmentId={}, mode={}, instructorId={}, cohortId={}",
                assignment.getId(), assignment.getMode(), assignment.getInstructorId(), studentCohortId);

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
                programVersion.getInstructorConstraintId(),
                programVersion.getInstructorAssignmentRule().getAllowExternalInstructors());

        var instructorConstraint = instructorConstraintService.findById(programVersion.getInstructorConstraintId());
        if (instructorConstraint == null
                || instructorConstraint.getMaxStudentsPerDegree() == null) {
            log.warn("[PRE-APPROVE] Missing instructor constraint, programVersionId={}, constraintId={}",
                    programVersionId, programVersion.getInstructorConstraintId());
            return ApprovalResultResponse.rejected("Không có thông tin ràng buộc instructor");
        }

        log.debug("[PRE-APPROVE] Instructor constraint loaded, maxStudentsPerDegree={}",
                instructorConstraint.getMaxStudentsPerDegree());

        // Lấy rule phân công từ ProgramVersion
        var assignmentRule = programVersion.getInstructorAssignmentRule();
        if (assignmentRule == null || assignmentRule.getMaxInstructorsPerStudent() == null) {
            log.warn("[PRE-APPROVE] Missing assignment rule, programVersionId={}", programVersion.getId());
            return ApprovalResultResponse.rejected("Không có thông tin ràng buộc số lượng người hướng dẫn cho sinh viên");
        }

        log.debug("[PRE-APPROVE] Assignment rule loaded, maxInstructorsPerStudent={}, minInternal={}, maxInternal={}, allowExternal={}",
                assignmentRule.getMaxInstructorsPerStudent(),
                assignmentRule.getMinInternalInstructors(),
                assignmentRule.getMaxInternalInstructors(),
                assignmentRule.getAllowExternalInstructors());

        int maxInstructorsPerStudent = assignmentRule.getMaxInstructorsPerStudent();

        List<InstructorAssignment> currentAssignments = instructorAssignmentRepository.findByStudentId(assignment.getStudentId());

        long activeCount = currentAssignments.stream()
                .filter(a -> a.getStatus() == AssignmentStatus.PENDING || a.getStatus() == AssignmentStatus.APPROVED)
                .count();

        log.debug("[PRE-APPROVE] Student assignment check, studentId={}, maxAllowed={}, currentActive={}",
                assignment.getStudentId(), maxInstructorsPerStudent, activeCount);

        if (activeCount >= maxInstructorsPerStudent) {
            log.warn("[PRE-APPROVE] Student exceeded max instructors, studentId={}, activeCount={}, maxAllowed={}",
                    assignment.getStudentId(), activeCount, maxInstructorsPerStudent);
            return ApprovalResultResponse.rejected(
                    String.format("Không thể đăng ký thêm người hướng dẫn. Số lượng tối đa cho phép là %d.", maxInstructorsPerStudent)
            );
        }

        log.debug("[PRE-APPROVE] Instructor degrees check, instructorId={}, degrees={}",
                assignment.getInstructorId(), instructorInfo.getDegreesList());
        AcademicDegree instructorDegree = AcademicDegreeUtil.getHighestDegree(instructorInfo.getDegreesList());
        if (instructorDegree == null) {
            log.warn("[PRE-APPROVE] Instructor has no valid degree, assignmentId={}, instructorId={}",
                    assignment.getId(), assignment.getInstructorId());
            return ApprovalResultResponse.rejected("Instructor không có degree hợp lệ");
        }

        log.debug("[PRE-APPROVE] Using instructor degree for constraint check, degree={}", instructorDegree);

        boolean isDoctoral = programVersion.getDegreeLevel() == DegreeLevel.DOCTORAL;
        Integer maxCount = instructorConstraint.getMaxStudentsPerDegree().get(instructorDegree);

        if (maxCount == null) {
            log.warn("[PRE-APPROVE] No max count for degree, assignmentId={}, degree={}, isDoctoral={}",
                    assignment.getId(), instructorDegree, isDoctoral);
            return ApprovalResultResponse.rejected(
                    String.format("Không có giới hạn cho degree %s", instructorDegree)
            );
        }

        double currentCount = isDoctoral
                ? instructorInfo.getDoctoralStudentCount()
                : instructorInfo.getMasterStudentCount();
        double addValue = isDoctoral
                ? GuidanceModeValue.fromGuidanceMode(assignment.getMode())
                : 1.0;

        log.info("[PRE-APPROVE] Instructor capacity check, instructorId={}, level={}, currentCount={}, addValue={}, maxCount={}, degree={}",
                assignment.getInstructorId(), isDoctoral ? "DOCTORAL" : "MASTER", currentCount, addValue, maxCount, instructorDegree);

        if ((currentCount + addValue) <= maxCount) {
            log.info("[PRE-APPROVE] Assignment approved - capacity available, assignmentId={}, totalAfter={}, maxAllowed={}",
                    assignment.getId(), (currentCount + addValue), maxCount);
            return ApprovalResultResponse.approved(addValue, isDoctoral);
        } else {
            log.info("[PRE-APPROVE] Assignment rejected - capacity exceeded, assignmentId={}, totalAfter={}, maxAllowed={}, degree={}",
                    assignment.getId(), (currentCount + addValue), maxCount, instructorDegree);
            return ApprovalResultResponse.rejected(
                    String.format(
                            "Vượt quá giới hạn: %.1f/%d cho degree %s",
                            (currentCount + addValue),
                            maxCount,
                            instructorDegree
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
                        "Instructor assignment", "id", assignmentId
                ));

        log.debug("[DECIDE-STATUS] Retrieved assignment, assignmentId={}, currentStatus={}",
                assignmentId, assignment.getStatus());

        if (assignment.getStatus() != AssignmentStatus.PENDING) {
            log.warn("[DECIDE-STATUS] Cannot decide non-pending assignment, assignmentId={}, currentStatus={}",
                    assignmentId, assignment.getStatus());
            return false;
        }

        FetcherUserByIdResponse instructorInfo = userGrpcClient.fetcherUserById(
                FetcherUserByIdRequest.newBuilder()
                        .setId(assignment.getInstructorId())    
                        .build()
        );
        log.debug("[DECIDE-STATUS] Retrieved instructor info, instructorId={}, name={}",
                instructorInfo.getId(), instructorInfo.getFullName());

        FetcherUserByIdResponse studentInfo = userGrpcClient.fetcherUserById(
                FetcherUserByIdRequest.newBuilder()
                        .setId(assignment.getStudentId())
                        .build()
        );
        String cohortId = studentInfo.getCohortId();
        log.debug("[DECIDE-STATUS] Retrieved student info, studentId={}, name={}, cohortId={}",
                studentInfo.getId(), studentInfo.getFullName(), cohortId);

        ApprovalResultResponse approvalResult =
                        preApproveAssignment(assignment, cohortId, instructorInfo);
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
            grpcUtil.incrementInstructorStudentCount(
                    assignment.getInstructorId(),
                    approvalResult.getAddValue(),
                    approvalResult.isDoctoral()
            );
            log.info("[DECIDE-STATUS] Incremented instructor count, instructorId={}, addValue={}, isDoctoral={}",
                    assignment.getInstructorId(), approvalResult.getAddValue(), approvalResult.isDoctoral());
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

        if (role == Role.INSTRUCTOR || role == Role.BOTH) {
            instructorInfo = userTransformationService.getInstructorInfoById(assignment.getInstructorId());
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

    private void validateNoActiveAssignment(String studentId, String instructorId) {
        List<InstructorAssignment> existingAssignments = instructorAssignmentRepository
                .findByStudentIdAndInstructorId(studentId, instructorId);

        boolean hasActiveAssignment = existingAssignments.stream()
                .anyMatch(assignment -> ACTIVE_STATUSES.contains(assignment.getStatus()));

        if (hasActiveAssignment) {
            log.warn("[CREATE] Active assignment exists, studentId={}, instructorId={}", studentId, instructorId);
            throw new DuplicateResourceException("Cặp sinh viên và người hướng dẫn đã có đăng ký đang hoạt động");
        }
    }
    
    private FetcherUserByIdResponse fetchUserById(String userId) {
        return userGrpcClient.fetcherUserById(
                FetcherUserByIdRequest.newBuilder().setId(userId).build()
        );
    }
    
    private void validatePreApproval(InstructorAssignmentCreateRequest request, String cohortId, FetcherUserByIdResponse instructorInfo) {
        InstructorAssignment temp = new InstructorAssignment();
        temp.setMode(request.getMode());
        temp.setStudentId(request.getStudentId());

        var approvalResult = preApproveAssignment(temp, cohortId, instructorInfo);
        if (!approvalResult.isApproved()) {
            String reason = formatRejectionReason(approvalResult.getReason());
            log.warn("[CREATE] Pre-approval failed, studentId={}, instructorId={}, reason={}",
                    request.getStudentId(), request.getInstructorId(), reason);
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
            FetcherUserByIdResponse instructorInfo = fetchUserById(assignment.getInstructorId());
            FetcherUserByIdResponse studentInfo = fetchUserById(assignment.getStudentId());
            
            ApprovalResultResponse approvalResult = preApproveAssignment(assignment, studentInfo.getCohortId(), instructorInfo);
            boolean isApproved = approvalResult.isApproved();
            
            updateAssignmentStatusAndHistory(assignment, isApproved, actorId, note, approvalResult.getReason());
            
            if (isApproved) {
                grpcUtil.incrementInstructorStudentCount(assignment.getInstructorId(), 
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

    private enum Role {STUDENT, INSTRUCTOR, BOTH}
}