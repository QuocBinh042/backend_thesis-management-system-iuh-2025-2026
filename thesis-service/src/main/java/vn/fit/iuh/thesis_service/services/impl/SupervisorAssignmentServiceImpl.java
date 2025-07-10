package vn.fit.iuh.thesis_service.services.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.devh.boot.grpc.client.inject.GrpcClient;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.fit.iuh.thesis_service.constants.enums.*;
import vn.fit.iuh.thesis_service.constants.enums.DegreeLevel;
import vn.fit.iuh.thesis_service.domain.SupervisorAssignment;
import vn.fit.iuh.thesis_service.domain.value.AssignmentHistory;
import vn.fit.iuh.thesis_service.dtos.request.BulkDecideSupervisorAssignmentByIdsRequest;
import vn.fit.iuh.thesis_service.dtos.request.SupervisorAssignmentCreateRequest;
import vn.fit.iuh.thesis_service.dtos.request.SupervisorAssignmentUpdateRequest;
import vn.fit.iuh.thesis_service.dtos.response.ApprovalResultResponse;
import vn.fit.iuh.thesis_service.dtos.response.PaginationResponse;
import vn.fit.iuh.thesis_service.dtos.response.SupervisorAssignmentInfoResponse;
import vn.fit.iuh.thesis_service.dtos.response.SupervisorAssignmentResponse;
import vn.fit.iuh.thesis_service.exceptions.DuplicateResourceException;
import vn.fit.iuh.thesis_service.exceptions.ResourceNotFoundException;
import vn.fit.iuh.thesis_service.exceptions.ValidationException;
import vn.fit.iuh.thesis_service.mappers.SupervisorAssignmentMapper;
import vn.fit.iuh.thesis_service.repositories.CohortRepository;
import vn.fit.iuh.thesis_service.repositories.ProgramVersionRepository;
import vn.fit.iuh.thesis_service.repositories.SupervisorAssignmentRepository;
import vn.fit.iuh.thesis_service.services.ClassGroupService;
import vn.fit.iuh.thesis_service.services.MajorService;
import vn.fit.iuh.thesis_service.services.PaginationService;
import vn.fit.iuh.thesis_service.services.SupervisorAssignmentService;
import vn.fit.iuh.thesis_service.services.SupervisorConstraintService;
import vn.iuh.grpc.*;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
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

    @Override
    @Transactional
    public SupervisorAssignmentResponse create(SupervisorAssignmentCreateRequest request) {
        List<SupervisorAssignment> existingAssignments =
                supervisorAssignmentRepository.findByStudentIdAndSupervisorId(
                        request.getStudentId(), request.getSupervisorId());

        if (!existingAssignments.isEmpty()) {
            log.warn(" Supervisor assignment with id {} already exists", request.getSupervisorId());
            throw new DuplicateResourceException("Cặp sinh viên và người hướng dẫn đã tồn tại");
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

        log.info("[DECIDE] Đã lấy studentInfo: id={}, name={}, cohortId={}", studentInfo.getId(), studentInfo.getFullName(), cohortId);
        var approvalResult = preApproveAssignment(temp, cohortId, supervisorInfo);
        if (!approvalResult.isApproved()) {
            String reason = approvalResult.getReason();
            if (reason == null || reason.isBlank()) {
                reason = "Không đủ điều kiện để đăng ký: Người hướng dẫn đã hết slot hướng dẫn cho bậc đào tạo này.";
            } else if (!reason.contains("Không") && !reason.contains("Từ chối")) {
                reason = "Không đủ điều kiện để đăng ký: " + reason;
            }
            throw new ValidationException(reason);
        }

        AssignmentHistory history = new AssignmentHistory();
        history.setAction(ActionType.CREATE);
        history.setActorId(request.getStudentId());
        history.setNote("ĐK mới");
        history.setCreatedAt(Instant.now());

        SupervisorAssignment assignment = new SupervisorAssignment();
        assignment.setRegistrationPeriod(request.getRegistrationPeriod());
        assignment.setStudentId(request.getStudentId());
        assignment.setSupervisorId(request.getSupervisorId());
        assignment.setMode(request.getMode());
        assignment.setStatus(request.getStatus());
        assignment.setAssignedDate(null);
        assignment.setEndedDate(null);
        assignment.getHistories().add(history);

        SupervisorAssignment saved = supervisorAssignmentRepository.save(assignment);

        return supervisorAssignmentMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public void delete(String id) {
        log.info("Deleting supervisor assignment with id: {}", id);

        if (!supervisorAssignmentRepository.existsById(id)) {
            throw new ResourceNotFoundException("Supervisor assignment", "id", id);
        }

        supervisorAssignmentRepository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public SupervisorAssignmentResponse findById(String id) {
        log.info("Finding supervisor assignment with id: {}", id);

        SupervisorAssignment assignment = supervisorAssignmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Supervisor assignment", "id", id));

        return supervisorAssignmentMapper.toResponse(assignment);
    }

    @Override
    @Transactional(readOnly = true)
    public PaginationResponse<SupervisorAssignmentResponse> findAll(int page, int pageSize) {
        log.info("Finding all supervisor assignments with page: {}, size: {}", page, pageSize);

        Pageable pageable = paginationService.createPageable(page, pageSize);
        Page<SupervisorAssignment> assignments =
                supervisorAssignmentRepository.findAll(pageable);

        return paginationService.paginate(
                assignments.map(supervisorAssignmentMapper::toResponse)
        );
    }

    @Override
    @Transactional(readOnly = true)
    public List<SupervisorAssignmentInfoResponse> findByStudentId(String studentId) {
        List<SupervisorAssignment> assignments =
                supervisorAssignmentRepository.findByStudentId(studentId);


        if (assignments.isEmpty()) {
            log.info("No supervisor assignments found for supervisor: {}", studentId);
        }

        return assignments.stream()
                .map(a -> mapToInfo(a, Role.SUPERVISOR))
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<SupervisorAssignmentInfoResponse> findBySupervisorId(String supervisorId) {
        List<SupervisorAssignment> assignments =
                supervisorAssignmentRepository.findBySupervisorId(supervisorId);

        if (assignments.isEmpty()) {
            log.info("No supervisor assignments found for student: {}", supervisorId);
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

        Pageable pageable = paginationService.createPageable(page, size);
        Page<SupervisorAssignment> assignments =
                supervisorAssignmentRepository.findByRegistrationPeriod(
                        registrationPeriodId, pageable);

        Page<SupervisorAssignmentInfoResponse> responsePage =
                assignments.map(a -> mapToInfo(a, Role.BOTH));

        return paginationService.paginate(responsePage);
    }

    @Override
    @Transactional(readOnly = true)
    public List<SupervisorAssignmentResponse> findByStudentIdAndSupervisorId(
            String studentId,
            String supervisorId) {

        List<SupervisorAssignment> assignments =
                supervisorAssignmentRepository.findByStudentIdAndSupervisorId(
                        studentId, supervisorId);

        if (assignments.isEmpty()) {
            log.info(
                    "No supervisor assignments found for student: {} and supervisor: {}",
                    studentId, supervisorId
            );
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

        log.info("Updating supervisor assignment with id: {}", id);

        SupervisorAssignment assignment = supervisorAssignmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Supervisor assignment", "id", id));

        if (assignment.getStatus() != request.getStatus()) {
            AssignmentHistory history = new AssignmentHistory();
            history.setAction(switch (request.getStatus()) {
                case APPROVED -> ActionType.APPROVE;
                case REJECTED -> ActionType.REJECT;
                case ENDED -> ActionType.ENDED;
                default -> ActionType.CREATE;
            });
            history.setActorId(request.getUpdatedBy());
            history.setNote(request.getNote());
            history.setCreatedAt(Instant.now());
            assignment.getHistories().add(history);
        }

        assignment.setStatus(request.getStatus());
        assignment.setMode(request.getMode());
        assignment.setEndedDate(request.getEndedDate());

        SupervisorAssignment saved = supervisorAssignmentRepository.save(assignment);

        log.info("Successfully updated supervisor assignment with id: {}", id);
        return supervisorAssignmentMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public int bulkDecideByIds(BulkDecideSupervisorAssignmentByIdsRequest request) {
        List<SupervisorAssignment> assignments = supervisorAssignmentRepository.findAllById(request.getIds());
        List<SupervisorAssignment> updated = new ArrayList<>();

        for (SupervisorAssignment a : assignments) {
            if (a.getStatus() != AssignmentStatus.PENDING) {
                log.info("[BULK-DECIDE] Skipping assignmentId={} because status={}", a.getId(), a.getStatus());
                continue;
            }

            // fetch supervisor
            FetcherUserByIdResponse sup;
            try {
                sup = userGrpcClientStudentServiceBlockingStub.fetcherUserById(
                        FetcherUserByIdRequest.newBuilder().setId(a.getSupervisorId()).build()
                );
            } catch (Exception e) {
                log.error("[BULK-DECIDE] gRPC fetch supervisor failed for id={}: {}", a.getSupervisorId(), e.getMessage());
                continue;
            }

            // fetch student → cohortId
            FetcherUserByIdResponse stu;
            try {
                stu = userGrpcClientStudentServiceBlockingStub.fetcherUserById(
                        FetcherUserByIdRequest.newBuilder().setId(a.getStudentId()).build()
                );
            } catch (Exception e) {
                log.error("[BULK-DECIDE] gRPC fetch student failed for id={}: {}", a.getStudentId(), e.getMessage());
                continue;
            }
            String cohortId = stu.getCohortId();

            // pre-approve
            ApprovalResultResponse res = preApproveAssignment(a, cohortId, sup);
            boolean ok = res.isApproved();
            a.setStatus(ok ? AssignmentStatus.APPROVED : AssignmentStatus.REJECTED);

            // history
            AssignmentHistory h = new AssignmentHistory();
            h.setAction(ok ? ActionType.APPROVE : ActionType.REJECT);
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
                log.info("[BULK-DECIDE] Approved assignmentId={}, addValue={}, doctoral={}",
                        a.getId(), res.getAddValue(), res.isDoctoral());
            } else {
                log.info("[BULK-DECIDE] Rejected assignmentId={}, reason={}", a.getId(), res.getReason());
            }

            updated.add(a);
        }

        if (!updated.isEmpty()) {
            supervisorAssignmentRepository.saveAll(updated);
        }
        return updated.size();
    }


    @Transactional(readOnly = true)
    public ApprovalResultResponse preApproveAssignment(
            SupervisorAssignment assignment,
            String studentCohortId,
            FetcherUserByIdResponse supervisorInfo) {

        log.info("[PRE-APPROVE] Kiểm tra điều kiện duyệt cho assignmentId={}, mode={}, supervisorId={}, cohortId={}", assignment.getId(), assignment.getMode(), assignment.getSupervisorId(), studentCohortId);

        var cohortOpt = cohortRepository.findById(studentCohortId);
        if (cohortOpt.isEmpty()) {
            log.warn("[PRE-APPROVE] Không tìm thấy cohort với id: {}", studentCohortId);
            return ApprovalResultResponse.rejected("Không tìm thấy thông tin cohort");
        }

        var cohort = cohortOpt.get();
        log.info("[PRE-APPROVE] Đã lấy cohort: id={}, name={}, programVersionId={}", cohort.getId(), cohort.getName(), cohort.getProgramVersionId());

        var programVersionOpt =
                programVersionRepository.findById(cohort.getProgramVersionId());
        if (programVersionOpt.isEmpty()) {
            log.warn(
                    "[PRE-APPROVE] Không tìm thấy ProgramVersion với id: {}",
                    cohort.getProgramVersionId()
            );
            return ApprovalResultResponse.rejected("Không tìm thấy thông tin chương trình");
        }

        var programVersion = programVersionOpt.get();
        log.info("[PRE-APPROVE] Đã lấy programVersion: id={}, name={}, degreeLevel={}, supervisorConstraintId={}, SupervisorAssignmentRule={}", programVersion.getId(), programVersion.getName(), programVersion.getDegreeLevel(), programVersion.getSupervisorConstraintId(), programVersion.getSupervisorAssignmentRule().getAllowExternalSupervisors());

        var supervisorConstraint = supervisorConstraintService.findById(programVersion.getSupervisorConstraintId());
        if (supervisorConstraint == null
                || supervisorConstraint.getMaxStudentsPerDegree() == null) {
            log.warn(
                    "[PRE-APPROVE] Không có supervisorConstraint hoặc maxStudentsPerDegree trong ProgramVersion: {}",
                    cohort.getProgramVersionId()
            );
            return ApprovalResultResponse.rejected("Không có thông tin ràng buộc supervisor");
        }

        // Log thông tin constraint của GV
        log.info("[PRE-APPROVE] supervisorConstraint: maxStudentsPerDegree={}", supervisorConstraint.getMaxStudentsPerDegree());

        // Lấy rule phân công từ ProgramVersion
        var assignmentRule = programVersion.getSupervisorAssignmentRule();
        if (assignmentRule == null || assignmentRule.getMaxSupervisorsPerStudent() == null) {
            log.warn("[PRE-APPROVE] Không có SupervisorAssignmentRule hoặc maxSupervisorsPerStudent trong ProgramVersion: {}", programVersion.getId());
            return ApprovalResultResponse.rejected("Không có thông tin ràng buộc số lượng người hướng dẫn cho sinh viên");
        }
        // Log thông tin rule của SV
        log.info("[PRE-APPROVE] assignmentRule: maxSupervisorsPerStudent={}, minInternalSupervisors={}, maxInternalSupervisors={}, allowExternalSupervisors={}",
                assignmentRule.getMaxSupervisorsPerStudent(),
                assignmentRule.getMinInternalSupervisors(),
                assignmentRule.getMaxInternalSupervisors(),
                assignmentRule.getAllowExternalSupervisors());
        int maxSupervisorsPerStudent = assignmentRule.getMaxSupervisorsPerStudent();
        log.warn("[PRE-APPROVE] maxSupervisorsPerStudent (from rule): {}", maxSupervisorsPerStudent);
        log.warn("[PRE-APPROVE] findByStudentId: {}", assignment.getStudentId());

        List<SupervisorAssignment> currentAssignments = supervisorAssignmentRepository.findByStudentId(assignment.getStudentId());
        log.warn("[PRE-APPROVE] currentAssignments: {}", currentAssignments);

        long activeCount = currentAssignments.stream()
                .filter(a -> a.getStatus() == AssignmentStatus.PENDING || a.getStatus() == AssignmentStatus.APPROVED)
                .count();
        log.warn("[PRE-APPROVE] activeCount: {}", activeCount);
        if (activeCount >= maxSupervisorsPerStudent) {
            log.warn("[PRE-APPROVE] Sinh viên đã đăng ký đủ số lượng người hướng dẫn cho phép: {}", maxSupervisorsPerStudent);
            return ApprovalResultResponse.rejected(
                    String.format("Không thể đăng ký thêm người hướng dẫn. Số lượng tối đa cho phép là %d.", maxSupervisorsPerStudent)
            );
        }

        log.info("[PRE-APPROVE] Supervisor degrees: {}", supervisorInfo.getDegreesList());
        AcademicDegree supervisorDegree = getHighestDegree(supervisorInfo.getDegreesList());
        if (supervisorDegree == null) {
            log.warn(
                    "[PRE-APPROVE] Supervisor không có degree hợp lệ, reject assignmentId={}",
                    assignment.getId()
            );
            return ApprovalResultResponse.rejected("Supervisor không có degree hợp lệ");
        }

        log.info("[PRE-APPROVE] Supervisor chọn degree để check constraint: {}", supervisorDegree);

        boolean isDoctoral =
                programVersion.getDegreeLevel() == DegreeLevel.DOCTORAL;
        Integer maxCount =
                supervisorConstraint.getMaxStudentsPerDegree().get(supervisorDegree);

        if (maxCount == null) {
            log.warn(
                    "[PRE-APPROVE] Không có maxCount cho degree {} ({}), reject assignmentId={}",
                    supervisorDegree,
                    isDoctoral ? "Tiến sĩ" : "Thạc sĩ",
                    assignment.getId()
            );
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

        log.info("[PRE-APPROVE] {}: currentCount={}, addValue={}, maxCount={}, degreeUsed={}", isDoctoral ? "Tiến sĩ" : "Thạc sĩ", currentCount, addValue, maxCount, supervisorDegree);

        if ((currentCount + addValue) <= maxCount) {
            log.info(
                    "[PRE-APPROVE] ĐỦ điều kiện duyệt assignmentId={}",
                    assignment.getId()
            );
            return ApprovalResultResponse.approved(addValue, isDoctoral);
        } else {
            log.info(
                    "[PRE-APPROVE] KHÔNG đủ điều kiện duyệt assignmentId={}: tổng={} vượt maxCount={} cho degree {}",
                    assignment.getId(),
                    (currentCount + addValue),
                    maxCount,
                    supervisorDegree
            );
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

        log.info("[DECIDE] Bắt đầu kiểm tra và cập nhật trạng thái assignmentId={}...", assignmentId);

        SupervisorAssignment assignment = supervisorAssignmentRepository.findById(assignmentId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Supervisor assignment", "id", assignmentId
                ));

        log.info("[DECIDE] Đã lấy assignment: {}", assignment.getId());

        if (assignment.getStatus() != AssignmentStatus.PENDING) {
            log.warn(
                    "[DECIDE] Không thể duyệt assignmentId={} vì trạng thái hiện tại là {} (chỉ cho phép duyệt khi trạng thái là PENDING)",
                    assignmentId,
                    assignment.getStatus()
            );
            return false;
        }

        FetcherUserByIdResponse supervisorInfo = userGrpcClientStudentServiceBlockingStub.fetcherUserById(
                FetcherUserByIdRequest.newBuilder()
                        .setId(assignment.getSupervisorId())
                        .build()
        );
        log.info("[DECIDE] Đã lấy supervisorInfo: id={}, name={}", supervisorInfo.getId(), supervisorInfo.getFullName());

        FetcherUserByIdResponse studentInfo = userGrpcClientStudentServiceBlockingStub.fetcherUserById(
                FetcherUserByIdRequest.newBuilder()
                        .setId(assignment.getStudentId())
                        .build()
        );
        String cohortId = studentInfo.getCohortId();
        log.info("[DECIDE] Đã lấy studentInfo: id={}, name={}, cohortId={}", studentInfo.getId(), studentInfo.getFullName(), cohortId);

        ApprovalResultResponse approvalResult =
                preApproveAssignment(assignment, cohortId, supervisorInfo);
        boolean canApprove = approvalResult.isApproved();

        log.info("[DECIDE] Kết quả kiểm tra điều kiện: {} - {}", canApprove ? "APPROVED" : "REJECTED", approvalResult.getReason());

        SupervisorAssignmentUpdateRequest req = new SupervisorAssignmentUpdateRequest();
        req.setStatus(canApprove ? AssignmentStatus.APPROVED : AssignmentStatus.REJECTED);
        req.setMode(
                updateRequest.getMode() != null
                        ? updateRequest.getMode()
                        : assignment.getMode()
        );
        req.setEndedDate(updateRequest.getEndedDate());
        req.setUpdatedBy(updateRequest.getUpdatedBy());
        // Nếu bị từ chối do không đủ slot, set note tiếng Việt rõ ràng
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
            log.info("[DECIDE] Đã cộng thêm {} sinh viên {} cho supervisorId={}", approvalResult.getAddValue(), approvalResult.isDoctoral() ? "tiến sĩ" : "thạc sĩ", assignment.getSupervisorId());
        }

        log.info("[DECIDE] Đã cập nhật trạng thái assignmentId={} thành {}", assignmentId, req.getStatus());
        return canApprove;
    }

    private void incrementSupervisorStudentCount(
            String supervisorId,
            double addValue,
            boolean isDoctoral) {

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
