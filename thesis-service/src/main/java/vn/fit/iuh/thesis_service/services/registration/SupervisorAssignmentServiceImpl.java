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
import vn.fit.iuh.thesis_service.domain.registration.SupervisorAssignment;
import vn.fit.iuh.thesis_service.domain.registration.AssignmentHistory;
import vn.fit.iuh.thesis_service.dtos.request.registration.BulkDecideSupervisorAssignmentByIdsRequest;
import vn.fit.iuh.thesis_service.dtos.request.registration.SupervisorAssignmentCreateRequest;
import vn.fit.iuh.thesis_service.dtos.request.registration.SupervisorAssignmentUpdateRequest;
import vn.fit.iuh.thesis_service.dtos.response.registration.ApprovalResultResponse;
import vn.fit.iuh.thesis_service.dtos.response.academic.PaginationResponse;
import vn.fit.iuh.thesis_service.dtos.response.registration.SupervisorAssignmentInfoResponse;
import vn.fit.iuh.thesis_service.dtos.response.registration.SupervisorAssignmentResponse;
import vn.fit.iuh.thesis_service.exceptions.DuplicateResourceException;
import vn.fit.iuh.thesis_service.exceptions.ResourceNotFoundException;
import vn.fit.iuh.thesis_service.exceptions.ValidationException;
import vn.fit.iuh.thesis_service.mappers.registration.SupervisorAssignmentMapper;
import vn.fit.iuh.thesis_service.repositories.academic.CohortRepository;
import vn.fit.iuh.thesis_service.repositories.academic.ProgramVersionRepository;
import vn.fit.iuh.thesis_service.repositories.registration.SupervisorAssignmentRepository;
import vn.fit.iuh.thesis_service.services.academic.ClassGroupService;
import vn.fit.iuh.thesis_service.services.academic.MajorService;
import vn.fit.iuh.thesis_service.services.PaginationService;
import vn.fit.iuh.thesis_service.services.academic.SupervisorConstraintService;
import vn.iuh.grpc.*;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class SupervisorAssignmentServiceImpl implements SupervisorAssignmentService {

    private final SupervisorAssignmentRepository supervisorAssignmentRepository;
    private final SupervisorAssignmentMapper supervisorAssignmentMapper;
    private final ProgramVersionRepository programVersionRepository;
    private final CohortRepository cohortRepository;
    private final MajorService majorService;
    private final PaginationService paginationService;
    private final ClassGroupService classGroupService;
    private final SupervisorConstraintService supervisorConstraintService;
    @GrpcClient("identity-service")
    private StudentServiceGrpc.StudentServiceBlockingStub userGrpcClientStudentServiceBlockingStub;

    private static final Set<AssignmentStatus> ACTIVE_STATUSES = Set.of(
            AssignmentStatus.PENDING,
            AssignmentStatus.ASSIGNED,
            AssignmentStatus.APPROVED,
            AssignmentStatus.OFFICIAL
    );

    @Override
    @Transactional
    public SupervisorAssignmentResponse create(SupervisorAssignmentCreateRequest request) {
        log.info("[CREATE-ASSIGNMENT] Creating supervisor assignment, studentId={}, supervisorId={}, mode={}",
                request.getStudentId(), request.getSupervisorId(), request.getMode());

        List<SupervisorAssignment> existingAssignments =
                supervisorAssignmentRepository.findByStudentIdAndSupervisorId(
                        request.getStudentId(), request.getSupervisorId());

        boolean hasActiveAssignment = existingAssignments.stream()
                .anyMatch(assignment -> ACTIVE_STATUSES.contains(assignment.getStatus()));

        if (hasActiveAssignment) {
            log.warn("[CREATE-ASSIGNMENT] Active supervisor assignment already exists, studentId={}, supervisorId={}, existingCount={}",
                    request.getStudentId(), request.getSupervisorId(), existingAssignments.size());
            throw new DuplicateResourceException("Cặp sinh viên và người hướng dẫn đã có đăng ký đang hoạt động");
        }

        // Kiểm tra điều kiện pre-approve trước khi tạo assignment
        // Lấy thông tin supervisor
        var supervisorInfo = userGrpcClientStudentServiceBlockingStub.fetcherUserById(
                FetcherUserByIdRequest.newBuilder().setId(request.getSupervisorId()).build()
        );
        // Lấy thông tin student để lấy cohortId
        var studentInfo = userGrpcClientStudentServiceBlockingStub.fetcherUserById(
                FetcherUserByIdRequest.newBuilder().setId(request.getStudentId()).build()
        );
        String cohortId = studentInfo.getCohortId();
        SupervisorAssignment temp = new SupervisorAssignment();
        temp.setMode(request.getMode());
        temp.setStudentId(request.getStudentId());

        log.info("[CREATE-ASSIGNMENT] Retrieved student info, studentId={}, studentName={}, cohortId={}",
                studentInfo.getId(), studentInfo.getFullName(), cohortId);

        var approvalResult = preApproveAssignment(temp, cohortId, supervisorInfo);
        if (!approvalResult.isApproved()) {
            String reason = approvalResult.getReason();
            if (reason == null || reason.isBlank()) {
                reason = "Không đủ điều kiện để đăng ký: Người hướng dẫn đã hết slot hướng dẫn cho bậc đào tạo này.";
            } else if (!reason.contains("Không") && !reason.contains("Từ chối")) {
                reason = "Không đủ điều kiện để đăng ký: " + reason;
            }
            log.warn("[CREATE-ASSIGNMENT] Pre-approval failed, studentId={}, supervisorId={}, reason={}",
                    request.getStudentId(), request.getSupervisorId(), reason);
            throw new ValidationException(reason);
        }

        AssignmentHistory history = new AssignmentHistory();
        history.setAction(ActionType.CREATED);
        history.setActorId(request.getStudentId());
        history.setNote("Đăng ký mới");
        history.setCreatedAt(Instant.now());

        SupervisorAssignment assignment = new SupervisorAssignment();
        assignment.setRegistrationPeriod(request.getRegistrationPeriod());
        assignment.setStudentId(request.getStudentId());
        assignment.setSupervisorId(request.getSupervisorId());
        assignment.setMode(request.getMode());
        assignment.setStatus(request.getStatus());
        assignment.getHistories().add(history);

        SupervisorAssignment saved = supervisorAssignmentRepository.save(assignment);
        log.info("[CREATE-ASSIGNMENT] Successfully created supervisor assignment, assignmentId={}, status={}",
                saved.getId(), saved.getStatus());

        return supervisorAssignmentMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public void delete(String id) {
        log.info("[DELETE-ASSIGNMENT] Deleting supervisor assignment, assignmentId={}", id);

        if (!supervisorAssignmentRepository.existsById(id)) {
            log.warn("[DELETE-ASSIGNMENT] Assignment not found, assignmentId={}", id);
            throw new ResourceNotFoundException("Supervisor assignment", "id", id);
        }

        supervisorAssignmentRepository.deleteById(id);
        log.info("[DELETE-ASSIGNMENT] Successfully deleted supervisor assignment, assignmentId={}", id);
    }

    @Override
    @Transactional(readOnly = true)
    public SupervisorAssignmentResponse findById(String id) {
        log.info("[FIND-ASSIGNMENT-BY-ID] Finding supervisor assignment, assignmentId={}", id);

        SupervisorAssignment assignment = supervisorAssignmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Supervisor assignment", "id", id));

        log.debug("[FIND-ASSIGNMENT-BY-ID] Found assignment, assignmentId={}, status={}", id, assignment.getStatus());
        return supervisorAssignmentMapper.toResponse(assignment);
    }

    @Override
    @Transactional(readOnly = true)
    public PaginationResponse<SupervisorAssignmentResponse> findAll(int page, int pageSize) {
        log.info("[FIND-ALL-ASSIGNMENTS] Finding all supervisor assignments, page={}, pageSize={}", page, pageSize);

        Pageable pageable = paginationService.createPageable(page, pageSize);
        Page<SupervisorAssignment> assignments =
                supervisorAssignmentRepository.findAll(pageable);

        log.info("[FIND-ALL-ASSIGNMENTS] Found assignments, totalElements={}, currentPage={}, totalPages={}",
                assignments.getTotalElements(), assignments.getNumber() + 1, assignments.getTotalPages());

        return paginationService.paginate(
                assignments.map(supervisorAssignmentMapper::toResponse)
        );
    }

    @Override
    @Transactional(readOnly = true)
    public List<SupervisorAssignmentInfoResponse> findByStudentId(String studentId) {
        log.info("[FIND-BY-STUDENT] Finding supervisor assignments by student, studentId={}", studentId);

        List<SupervisorAssignment> assignments =
                supervisorAssignmentRepository.findByStudentId(studentId);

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
    public List<SupervisorAssignmentInfoResponse> findBySupervisorId(String supervisorId) {
        log.info("[FIND-BY-SUPERVISOR] Finding supervisor assignments by supervisor, supervisorId={}", supervisorId);

        List<SupervisorAssignment> assignments =
                supervisorAssignmentRepository.findBySupervisorId(supervisorId);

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
    public PaginationResponse<SupervisorAssignmentInfoResponse> findByRegistrationPeriod(
            String registrationPeriodId,
            int page,
            int size) {

        log.info("[FIND-BY-PERIOD] Finding assignments by registration period, periodId={}, page={}, size={}",
                registrationPeriodId, page, size);

        Pageable pageable = paginationService.createPageable(page, size);
        Page<SupervisorAssignment> assignments =
                supervisorAssignmentRepository.findByRegistrationPeriod(
                        registrationPeriodId, pageable);

        Page<SupervisorAssignmentInfoResponse> responsePage =
                assignments.map(a -> mapToInfo(a, Role.BOTH));

        log.info("[FIND-BY-PERIOD] Found assignments by period, periodId={}, totalElements={}, currentPage={}, totalPages={}",
                registrationPeriodId, responsePage.getTotalElements(), responsePage.getNumber() + 1, responsePage.getTotalPages());

        return paginationService.paginate(responsePage);
    }

    @Override
    @Transactional(readOnly = true)
    public List<SupervisorAssignmentResponse> findByStudentIdAndSupervisorId(
            String studentId,
            String supervisorId) {

        log.info("[FIND-BY-PAIR] Finding assignments by student-supervisor pair, studentId={}, supervisorId={}",
                studentId, supervisorId);

        List<SupervisorAssignment> assignments =
                supervisorAssignmentRepository.findByStudentIdAndSupervisorId(
                        studentId, supervisorId);

        if (assignments.isEmpty()) {
            log.info("[FIND-BY-PAIR] No assignments found for pair, studentId={}, supervisorId={}",
                    studentId, supervisorId);
        } else {
            log.info("[FIND-BY-PAIR] Found assignments for pair, studentId={}, supervisorId={}, count={}",
                    studentId, supervisorId, assignments.size());
        }

        return assignments.stream()
                .map(supervisorAssignmentMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public SupervisorAssignmentResponse update(
            String id,
            SupervisorAssignmentUpdateRequest request) {

        log.info("[UPDATE-ASSIGNMENT] Updating supervisor assignment, assignmentId={}, newStatus={}",
                id, request.getStatus());

        SupervisorAssignment assignment = supervisorAssignmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Supervisor assignment", "id", id));

        if (assignment.getStatus() != request.getStatus()) {
            AssignmentHistory history = new AssignmentHistory();
            history.setAction(switch (request.getStatus()) {
                case APPROVED -> ActionType.APPROVED;
                case REJECTED -> ActionType.REJECTED;
                case ENDED -> ActionType.ENDED;
                default -> ActionType.CREATED;
            });
            history.setActorId(request.getUpdatedBy());
            history.setNote(request.getNote());
            history.setCreatedAt(Instant.now());
            assignment.getHistories().add(history);

            log.debug("[UPDATE-ASSIGNMENT] Added history entry, assignmentId={}, action={}, actorId={}",
                    id, history.getAction(), history.getActorId());
        }

        assignment.setStatus(request.getStatus());
        assignment.setMode(request.getMode());

        SupervisorAssignment saved = supervisorAssignmentRepository.save(assignment);

        log.info("[UPDATE-ASSIGNMENT] Successfully updated assignment, assignmentId={}, finalStatus={}",
                id, saved.getStatus());
        return supervisorAssignmentMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public int bulkDecideByIds(BulkDecideSupervisorAssignmentByIdsRequest request) {
        log.info("[BULK-DECIDE] Starting bulk decision process, assignmentCount={}, actorId={}",
                request.getIds().size(), request.getActorId());

        List<SupervisorAssignment> assignments = supervisorAssignmentRepository.findAllById(request.getIds());
        List<SupervisorAssignment> updated = new ArrayList<>();

        for (SupervisorAssignment a : assignments) {
            if (a.getStatus() != AssignmentStatus.PENDING) {
                log.debug("[BULK-DECIDE] Skipping assignment - not pending, assignmentId={}, currentStatus={}",
                        a.getId(), a.getStatus());
                continue;
            }

            // fetch supervisor
            FetcherUserByIdResponse sup;
            try {
                sup = userGrpcClientStudentServiceBlockingStub.fetcherUserById(
                        FetcherUserByIdRequest.newBuilder().setId(a.getSupervisorId()).build()
                );
            } catch (Exception e) {
                log.error("[BULK-DECIDE] Failed to fetch supervisor info, assignmentId={}, supervisorId={}, error={}",
                        a.getId(), a.getSupervisorId(), e.getMessage());
                continue;
            }

            // fetch student → cohortId
            FetcherUserByIdResponse stu;
            try {
                stu = userGrpcClientStudentServiceBlockingStub.fetcherUserById(
                        FetcherUserByIdRequest.newBuilder().setId(a.getStudentId()).build()
                );
            } catch (Exception e) {
                log.error("[BULK-DECIDE] Failed to fetch student info, assignmentId={}, studentId={}, error={}",
                        a.getId(), a.getStudentId(), e.getMessage());
                continue;
            }
            String cohortId = stu.getCohortId();

            // pre-approve
            ApprovalResultResponse res = preApproveAssignment(a, cohortId, sup);
            boolean ok = res.isApproved();
            a.setStatus(ok ? AssignmentStatus.APPROVED : AssignmentStatus.REJECTED);

            // history
            AssignmentHistory h = new AssignmentHistory();
            h.setAction(ok ? ActionType.APPROVED : ActionType.REJECTED);
            h.setActorId(request.getActorId());
            if (!ok) {
                String reason = res.getReason();
                if (reason == null || reason.isBlank()) {
                    reason = "Từ chối: Người hướng dẫn đã hết slot hướng dẫn cho bậc đào tạo này.";
                } else if (!reason.contains("Từ chối") && !reason.contains("Không")) {
                    reason = "Từ chối: " + reason;
                }
                h.setNote(reason);
            } else {
                h.setNote(request.getNote());
            }
            h.setCreatedAt(Instant.now());
            a.getHistories().add(h);

            if (ok) {
                incrementSupervisorStudentCount(a.getSupervisorId(), res.getAddValue(), res.isDoctoral());
                log.info("[BULK-DECIDE] Approved assignment, assignmentId={}, supervisorId={}, addValue={}, isDoctoral={}",
                        a.getId(), a.getSupervisorId(), res.getAddValue(), res.isDoctoral());
            } else {
                log.info("[BULK-DECIDE] Rejected assignment, assignmentId={}, reason={}", a.getId(), res.getReason());
            }

            updated.add(a);
        }

        if (!updated.isEmpty()) {
            supervisorAssignmentRepository.saveAll(updated);
        }

        log.info("[BULK-DECIDE] Completed bulk decision process, processedCount={}, totalRequested={}",
                updated.size(), request.getIds().size());
        return updated.size();
    }

    @Transactional(readOnly = true)
    public ApprovalResultResponse preApproveAssignment(
            SupervisorAssignment assignment,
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

        List<SupervisorAssignment> currentAssignments = supervisorAssignmentRepository.findByStudentId(assignment.getStudentId());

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
        AcademicDegree supervisorDegree = getHighestDegree(supervisorInfo.getDegreesList());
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
            SupervisorAssignmentUpdateRequest updateRequest) {

        log.info("[DECIDE-STATUS] Starting decision process, assignmentId={}, updatedBy={}",
                assignmentId, updateRequest.getUpdatedBy());

        SupervisorAssignment assignment = supervisorAssignmentRepository.findById(assignmentId)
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

        FetcherUserByIdResponse supervisorInfo = userGrpcClientStudentServiceBlockingStub.fetcherUserById(
                FetcherUserByIdRequest.newBuilder()
                        .setId(assignment.getSupervisorId())
                        .build()
        );
        log.debug("[DECIDE-STATUS] Retrieved supervisor info, supervisorId={}, name={}",
                supervisorInfo.getId(), supervisorInfo.getFullName());

        FetcherUserByIdResponse studentInfo = userGrpcClientStudentServiceBlockingStub.fetcherUserById(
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

        SupervisorAssignmentUpdateRequest req = new SupervisorAssignmentUpdateRequest();
        req.setStatus(canApprove ? AssignmentStatus.APPROVED : AssignmentStatus.REJECTED);
        req.setMode(
                updateRequest.getMode() != null
                        ? updateRequest.getMode()
                        : assignment.getMode()
        );
        req.setEndedDate(updateRequest.getEndedDate());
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
            incrementSupervisorStudentCount(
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

    private void incrementSupervisorStudentCount(
            String supervisorId,
            double addValue,
            boolean isDoctoral) {

        log.debug("[INCREMENT-COUNT] Incrementing supervisor student count, supervisorId={}, addValue={}, isDoctoral={}",
                supervisorId, addValue, isDoctoral);

        IncrementSupervisorStudentCountRequest request =
                IncrementSupervisorStudentCountRequest.newBuilder()
                        .setSupervisorId(supervisorId)
                        .setAddValue(addValue)
                        .setIsDoctoral(isDoctoral)
                        .build();

        userGrpcClientStudentServiceBlockingStub.incrementSupervisorStudentCount(request);
    }

    private AcademicDegree getHighestDegree(List<String> degreesList) {
        if (degreesList == null || degreesList.isEmpty()) {
            return null;
        }
        if (degreesList.contains("PROFESSOR")) return AcademicDegree.PROFESSOR;
        if (degreesList.contains("ASSOCIATE_PROFESSOR")) return AcademicDegree.ASSOCIATE_PROFESSOR;
        if (degreesList.contains("DOCTOR_OF_SCIENCE")) return AcademicDegree.DOCTOR_OF_SCIENCE;
        if (degreesList.contains("DOCTOR")) return AcademicDegree.DOCTOR;
        if (degreesList.contains("MASTER")) return AcademicDegree.MASTER;
        return null;
    }

    private SupervisorAssignmentInfoResponse mapToInfo(
            SupervisorAssignment assignment,
            Role role) {

        SupervisorAssignmentInfoResponse.StudentInfo studentInfo = null;
        SupervisorAssignmentInfoResponse.InstructorInfo instructorInfo = null;

        if (role == Role.STUDENT || role == Role.BOTH) {
            var student = userGrpcClientStudentServiceBlockingStub.getUserByIdAnyRole(
                    GetUserByIdRequest.newBuilder()
                            .setUserId(assignment.getStudentId())
                            .build()
            );
            String major = majorService.findById(student.getMajorId()).getName();
            String classCode = classGroupService.findById(student.getClassGroupId()).getCode();

            studentInfo = SupervisorAssignmentInfoResponse.StudentInfo.builder()
                    .id(student.getId())
                    .personCode(student.getUsername())
                    .fullName(student.getFullName())
                    .dateOfBirth(student.getDateOfBirth())
                    .gender(student.getGender())
                    .email(student.getEmail())
                    .facultyName(student.getFacultyName())
                    .majorName(major)
                    .classGroup(classCode)
                    .build();
        }

        if (role == Role.SUPERVISOR || role == Role.BOTH) {
            var instructor = userGrpcClientStudentServiceBlockingStub.fetcherUserById(
                    FetcherUserByIdRequest.newBuilder()
                            .setId(assignment.getSupervisorId())
                            .build()
            );
            instructorInfo = SupervisorAssignmentInfoResponse.InstructorInfo.builder()
                    .id(instructor.getId())
                    .personCode(instructor.getUsername())
                    .fullName(instructor.getFullName())
                    .email(instructor.getEmail())
                    .organization(instructor.getOrganization())
                    .position(instructor.getPosition())
                    .degrees(instructor.getDegreesList().stream().toList())
                    .isInternal(instructor.getIsInternal())
                    .facultyName(instructor.getFacultyName())
                    .masterCount(instructor.getMasterStudentCount())
                    .doctoralCount(instructor.getDoctoralStudentCount())
                    .build();
        }

        List<SupervisorAssignmentInfoResponse.HistoryInfo> historyInfos =
                assignment.getHistories().stream()
                        .map(h -> SupervisorAssignmentInfoResponse.HistoryInfo.builder()
                                .action(h.getAction())
                                .actorId(h.getActorId())
                                .note(h.getNote())
                                .createdAt(h.getCreatedAt().toString())
                                .build())
                        .toList();

        return new SupervisorAssignmentInfoResponse(
                assignment.getId(),
                assignment.getStudentId(),
                assignment.getSupervisorId(),
                studentInfo,
                instructorInfo,
                assignment.getStatus(),
                assignment.getMode(),
                historyInfos
        );
    }

    private enum Role {STUDENT, SUPERVISOR, BOTH}
}