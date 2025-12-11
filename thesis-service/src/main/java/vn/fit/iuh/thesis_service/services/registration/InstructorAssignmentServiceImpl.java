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
import vn.fit.iuh.thesis_service.domain.academic.GuidanceValue;
import vn.fit.iuh.thesis_service.domain.registration.InstructorAssignment;
import vn.fit.iuh.thesis_service.domain.registration.AssignmentHistory;
import vn.fit.iuh.thesis_service.dtos.request.registration.*;
import vn.fit.iuh.thesis_service.dtos.response.registration.*;
import vn.fit.iuh.thesis_service.dtos.response.common.PaginationResponse;
import vn.fit.iuh.thesis_service.dtos.response.user.InstructorInfoResponse;
import vn.fit.iuh.thesis_service.dtos.response.user.StudentInfoResponse;
import vn.fit.iuh.thesis_service.exceptions.DuplicateResourceException;
import vn.fit.iuh.thesis_service.exceptions.ResourceNotFoundException;
import vn.fit.iuh.thesis_service.exceptions.ValidationException;
import vn.fit.iuh.thesis_service.mappers.registration.InstructorAssignmentMapper;
import vn.fit.iuh.thesis_service.domain.academic.ProgramVersion;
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
import java.util.*;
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
    private final StudentRegistrationService studentRegistrationService;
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
        
        // Add assignment to student registration
        try {
            studentRegistrationService.addInstructorAssignmentToStudent(
                    request.getStudentId(), 
                    savedAssignment.getId(),
                    request.getRegistrationPeriodId()
            );
        } catch (Exception e) {
            log.warn("[CREATE] Failed to update student registration, studentId={}, assignmentId={}, error={}", 
                    request.getStudentId(), savedAssignment.getId(), e.getMessage());
        }
        
        try {
            if (!instructorInfo.getIsInternal()) {
                grpcUtil.incrementInstructorStudentCount(request.getInstructorId(), 0.0, false);
            }
        } catch (Exception e) {
            log.warn("[CREATE] Failed to update instructor isApproved, instructorId={}, error={}", 
                    request.getInstructorId(), e.getMessage());
        }
        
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
        return preApproveAssignment(assignment, studentCohortId, instructorInfo, false);
    }
    
    @Transactional(readOnly = true)
    public ApprovalResultResponse preApproveAssignment(
            InstructorAssignment assignment,
            String studentCohortId,
            FetcherUserByIdResponse instructorInfo,
            boolean skipStudentCountCheck) {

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
        log.debug("[PRE-APPROVE] Retrieved program version, programVersionId={}, name={}, degreeLevel={}, constraintId={}",
                programVersion.getId(), programVersion.getName(), programVersion.getDegreeLevel(),
                programVersion.getInstructorConstraintId());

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
        if (assignmentRule == null || assignmentRule.getMaxCount() == null) {
            log.warn("[PRE-APPROVE] Missing assignment rule, programVersionId={}", programVersion.getId());
            return ApprovalResultResponse.rejected("Không có thông tin ràng buộc số lượng người hướng dẫn cho sinh viên");
        }

        log.debug("[PRE-APPROVE] Assignment rule loaded, maxCount={}, internalCount={}, externalCount={}",
                assignmentRule.getMaxCount(),
                assignmentRule.getInternalCount(),
                assignmentRule.getExternalCount());

        int maxInstructorsPerStudent = assignmentRule.getMaxCount();

        if (!skipStudentCountCheck) {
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
        } else {
            log.debug("[PRE-APPROVE] Skipping student count check for bulk assignment, studentId={}, maxAllowed={}",
                    assignment.getStudentId(), maxInstructorsPerStudent);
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
        
        GuidanceMode assignmentMode = assignment.getMode();
        if (assignmentMode == null) {
            log.warn("[PRE-APPROVE] Assignment mode is NULL! Using default INDEPENDENT for doctoral, INTERNAL_INSTRUCTOR for master");
            assignmentMode = isDoctoral ? GuidanceMode.INDEPENDENT : GuidanceMode.INTERNAL_INSTRUCTOR;
            assignment.setMode(assignmentMode);
        }
        
        double addValue = getGuidanceValueFromProgramOrDefault(
                programVersion, 
                assignmentMode, 
                isDoctoral
        );
        
        if (!isDoctoral && (assignmentMode == GuidanceMode.INTERNAL_INSTRUCTOR || assignmentMode == GuidanceMode.EXTERNAL_INSTRUCTOR)) {
            addValue = adjustMasterInstructorValue(
                    assignment.getStudentId(), 
                    assignmentMode, 
                    addValue, 
                    programVersion
            );
        }
        
        log.debug("[PRE-APPROVE] Calculated addValue: mode={}, addValue={}, isDoctoral={}, fromProgramVersion={}", 
                assignmentMode, addValue, isDoctoral, programVersion.getGuidanceValues() != null);

        log.info("[PRE-APPROVE] Instructor capacity check, instructorId={}, level={}, currentCount={}, addValue={}, maxCount={}, degree={}, assignmentMode={}",
                assignment.getInstructorId(), isDoctoral ? "DOCTORAL" : "MASTER", currentCount, addValue, maxCount, instructorDegree, assignmentMode);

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

    private double adjustMasterInstructorValue(
            String studentId,
            GuidanceMode currentMode,
            double currentValue,
            ProgramVersion programVersion) {
        
        List<InstructorAssignment> existingAssignments = instructorAssignmentRepository.findByStudentId(studentId);
        
        List<InstructorAssignment> activeAssignments = existingAssignments.stream()
                .filter(a -> a.getStatus() == AssignmentStatus.PENDING || 
                            a.getStatus() == AssignmentStatus.APPROVED)
                .collect(Collectors.toList());
        
        GuidanceMode otherMode = currentMode == GuidanceMode.INTERNAL_INSTRUCTOR 
                ? GuidanceMode.EXTERNAL_INSTRUCTOR 
                : GuidanceMode.INTERNAL_INSTRUCTOR;
        
        boolean hasOtherType = activeAssignments.stream()
                .anyMatch(a -> a.getMode() == otherMode);
        
        if (hasOtherType) {
            // Có instructor loại khác → tính theo công thức INTERNAL + EXTERNAL = 1.0
            double otherValue = getGuidanceValueFromProgramOrDefault(programVersion, otherMode, false);
            double adjustedValue = 1.0 - otherValue;
            
            log.info("[ADJUST-MASTER-VALUE] Student has both instructor types. " +
                    "studentId={}, currentMode={}, otherMode={}, otherValue={}, adjustedValue={}", 
                    studentId, currentMode, otherMode, otherValue, adjustedValue);
            
            return adjustedValue;
        } else {
            // Chỉ có một loại instructor → kiểm tra số lượng instructor cùng loại đã được APPROVED
            long approvedSameTypeCount = activeAssignments.stream()
                    .filter(a -> a.getMode() == currentMode)
                    .filter(a -> a.getStatus() == AssignmentStatus.APPROVED)
                    .count();
            
            // Tổng số instructor cùng loại = đã APPROVED + 1 (instructor hiện tại đang được duyệt)
            long totalSameTypeInstructors = approvedSameTypeCount + 1;
            
            // Chia đều value cho các instructor cùng loại (tổng luôn là 1.0)
            double adjustedValue = 1.0 / totalSameTypeInstructors;
            
            log.info("[ADJUST-MASTER-VALUE] Student has {} instructor(s) of same type ({}). " +
                    "studentId={}, currentMode={}, approvedCount={}, totalCount={}, adjustedValue={}", 
                    totalSameTypeInstructors, currentMode, studentId, currentMode, 
                    approvedSameTypeCount, totalSameTypeInstructors, adjustedValue);
            
            return adjustedValue;
        }
    }
    
    private void rebalanceSameTypeInstructorCounts(
            String studentId, 
            GuidanceMode mode, 
            String currentAssignmentId,
            boolean isDoctoral) {
        
        log.info("[REBALANCE-INSTRUCTORS] Starting rebalance for studentId={}, mode={}", studentId, mode);
        
        try {
            List<InstructorAssignment> existingAssignments = instructorAssignmentRepository.findByStudentId(studentId);
            
            List<InstructorAssignment> approvedSameType = existingAssignments.stream()
                    .filter(a -> a.getStatus() == AssignmentStatus.APPROVED)
                    .filter(a -> a.getMode() == mode)
                    .filter(a -> !a.getId().equals(currentAssignmentId))
                    .collect(Collectors.toList());
            
            if (approvedSameType.isEmpty()) {
                log.info("[REBALANCE-INSTRUCTORS] No previous approved instructors to rebalance, studentId={}, mode={}", 
                        studentId, mode);
                return;
            }
            
            GuidanceMode otherMode = mode == GuidanceMode.INTERNAL_INSTRUCTOR 
                    ? GuidanceMode.EXTERNAL_INSTRUCTOR 
                    : GuidanceMode.INTERNAL_INSTRUCTOR;
            
            boolean hasOtherType = existingAssignments.stream()
                    .filter(a -> a.getStatus() == AssignmentStatus.APPROVED || a.getStatus() == AssignmentStatus.PENDING)
                    .anyMatch(a -> a.getMode() == otherMode);
            
            if (hasOtherType) {
                log.info("[REBALANCE-INSTRUCTORS] Student has both instructor types, no rebalance needed for same type. " +
                        "studentId={}, mode={}", studentId, mode);
                return;
            }
            
            int previousCount = approvedSameType.size();
            int newCount = previousCount + 1;
            
            double oldValuePerInstructor = 1.0 / previousCount;
            double newValuePerInstructor = 1.0 / newCount;
            double adjustmentPerInstructor = newValuePerInstructor - oldValuePerInstructor;
            
            log.info("[REBALANCE-INSTRUCTORS] Rebalancing {} approved instructors. " +
                    "oldValue={}, newValue={}, adjustment={}, studentId={}, mode={}", 
                    approvedSameType.size(), oldValuePerInstructor, newValuePerInstructor, 
                    adjustmentPerInstructor, studentId, mode);
            
            int successCount = 0;
            for (InstructorAssignment assignment : approvedSameType) {
                try {
                    grpcUtil.incrementInstructorStudentCount(
                            assignment.getInstructorId(), 
                            adjustmentPerInstructor,
                            isDoctoral
                    );
                    successCount++;
                    log.debug("[REBALANCE-INSTRUCTORS] Adjusted count for instructorId={}, adjustment={}", 
                            assignment.getInstructorId(), adjustmentPerInstructor);
                } catch (Exception e) {
                    log.error("[REBALANCE-INSTRUCTORS] Failed to adjust instructor count, " +
                            "instructorId={}, adjustment={}, error={}", 
                            assignment.getInstructorId(), adjustmentPerInstructor, e.getMessage());
                }
            }
            
            log.info("[REBALANCE-INSTRUCTORS] Rebalance completed successfully. " +
                    "adjusted={}/{}, studentId={}, mode={}", 
                    successCount, approvedSameType.size(), studentId, mode);
            
        } catch (Exception e) {
            log.error("[REBALANCE-INSTRUCTORS] Error during rebalance, studentId={}, mode={}, error={}", 
                    studentId, mode, e.getMessage(), e);
        }
    }
    
    private double calculateCurrentInstructorValue(
            String studentId,
            GuidanceMode mode,
            String assignmentId,
            ProgramVersion programVersion) {
        
        List<InstructorAssignment> existingAssignments = instructorAssignmentRepository.findByStudentId(studentId);
        
        long approvedSameTypeCount = existingAssignments.stream()
                .filter(a -> a.getStatus() == AssignmentStatus.APPROVED)
                .filter(a -> a.getMode() == mode)
                .count();
        
        GuidanceMode otherMode = mode == GuidanceMode.INTERNAL_INSTRUCTOR 
                ? GuidanceMode.EXTERNAL_INSTRUCTOR 
                : GuidanceMode.INTERNAL_INSTRUCTOR;
        
        boolean hasOtherType = existingAssignments.stream()
                .filter(a -> a.getStatus() == AssignmentStatus.APPROVED || a.getStatus() == AssignmentStatus.PENDING)
                .anyMatch(a -> a.getMode() == otherMode);
        
        if (hasOtherType) {
            double otherValue = getGuidanceValueFromProgramOrDefault(programVersion, otherMode, false);
            return 1.0 - otherValue;
        } else {
            return 1.0 / approvedSameTypeCount;
        }
    }
    
    private void rebalanceAfterRemoval(
            String studentId,
            GuidanceMode mode,
            String removedAssignmentId,
            boolean isDoctoral) {
        
        log.info("[REBALANCE-AFTER-REMOVAL] Starting rebalance after removal, studentId={}, mode={}", studentId, mode);
        
        try {
            List<InstructorAssignment> existingAssignments = instructorAssignmentRepository.findByStudentId(studentId);
            
            List<InstructorAssignment> remainingApproved = existingAssignments.stream()
                    .filter(a -> a.getStatus() == AssignmentStatus.APPROVED)
                    .filter(a -> a.getMode() == mode)
                    .filter(a -> !a.getId().equals(removedAssignmentId))
                    .collect(Collectors.toList());
            
            if (remainingApproved.isEmpty()) {
                log.info("[REBALANCE-AFTER-REMOVAL] No remaining approved instructors, studentId={}, mode={}", 
                        studentId, mode);
                return;
            }
            
            GuidanceMode otherMode = mode == GuidanceMode.INTERNAL_INSTRUCTOR 
                    ? GuidanceMode.EXTERNAL_INSTRUCTOR 
                    : GuidanceMode.INTERNAL_INSTRUCTOR;
            
            boolean hasOtherType = existingAssignments.stream()
                    .filter(a -> a.getStatus() == AssignmentStatus.APPROVED || a.getStatus() == AssignmentStatus.PENDING)
                    .anyMatch(a -> a.getMode() == otherMode);
            
            if (hasOtherType) {
                log.info("[REBALANCE-AFTER-REMOVAL] Student has both instructor types, no rebalance needed. " +
                        "studentId={}, mode={}", studentId, mode);
                return;
            }
            
            int oldCount = remainingApproved.size() + 1;
            int newCount = remainingApproved.size();
            
            double oldValuePerInstructor = 1.0 / oldCount;
            double newValuePerInstructor = 1.0 / newCount;
            double adjustmentPerInstructor = newValuePerInstructor - oldValuePerInstructor;
            
            log.info("[REBALANCE-AFTER-REMOVAL] Rebalancing {} remaining instructors. " +
                    "oldValue={}, newValue={}, adjustment={}, studentId={}, mode={}", 
                    remainingApproved.size(), oldValuePerInstructor, newValuePerInstructor, 
                    adjustmentPerInstructor, studentId, mode);
            
            int successCount = 0;
            for (InstructorAssignment assignment : remainingApproved) {
                try {
                    grpcUtil.incrementInstructorStudentCount(
                            assignment.getInstructorId(),
                            adjustmentPerInstructor,
                            isDoctoral
                    );
                    successCount++;
                    log.debug("[REBALANCE-AFTER-REMOVAL] Adjusted count for instructorId={}, adjustment={}", 
                            assignment.getInstructorId(), adjustmentPerInstructor);
                } catch (Exception e) {
                    log.error("[REBALANCE-AFTER-REMOVAL] Failed to adjust instructor count, " +
                            "instructorId={}, adjustment={}, error={}", 
                            assignment.getInstructorId(), adjustmentPerInstructor, e.getMessage());
                }
            }
            
            log.info("[REBALANCE-AFTER-REMOVAL] Rebalance completed successfully. " +
                    "adjusted={}/{}, studentId={}, mode={}", 
                    successCount, remainingApproved.size(), studentId, mode);
            
        } catch (Exception e) {
            log.error("[REBALANCE-AFTER-REMOVAL] Error during rebalance, studentId={}, mode={}, error={}", 
                    studentId, mode, e.getMessage(), e);
        }
    }
    
    private double getGuidanceValueFromProgramOrDefault(
            ProgramVersion programVersion,
            GuidanceMode mode,
            boolean isDoctoral) {
        
        if (programVersion.getGuidanceValues() == null || programVersion.getGuidanceValues().isEmpty()) {
            log.error("[GET-GUIDANCE-VALUE] CRITICAL: ProgramVersion has null or empty guidanceValues map, programVersionId={}, programVersionName={}", 
                    programVersion.getId(), programVersion.getName());
            throw new IllegalStateException(
                    String.format("ProgramVersion '%s' không có guidance values. Vui lòng kiểm tra cấu hình chương trình.", 
                            programVersion.getName())
            );
        }
        
        try {
            GuidanceModeValue modeValue = GuidanceModeValue.valueOf(mode.name());
            GuidanceValue guidanceValueObj = programVersion.getGuidanceValues().get(modeValue);
            
            if (guidanceValueObj == null) {
                log.error("[GET-GUIDANCE-VALUE] CRITICAL: GuidanceValue not found for mode={} in ProgramVersion, programVersionId={}, availableModes={}", 
                        mode, programVersion.getId(), programVersion.getGuidanceValues().keySet());
                throw new IllegalStateException(
                        String.format("Không tìm thấy guidance value cho mode '%s' trong ProgramVersion '%s'. Available modes: %s", 
                                mode, programVersion.getName(), programVersion.getGuidanceValues().keySet())
                );
            }
            
            if (guidanceValueObj.getValue() == null) {
                log.error("[GET-GUIDANCE-VALUE] CRITICAL: GuidanceValue.value is null for mode={}, programVersionId={}", 
                        mode, programVersion.getId());
                throw new IllegalStateException(
                        String.format("Guidance value cho mode '%s' trong ProgramVersion '%s' là null. Vui lòng kiểm tra cấu hình.", 
                                mode, programVersion.getName())
                );
            }
            
            log.debug("[GET-GUIDANCE-VALUE] Found guidance value in ProgramVersion: mode={}, value={}, programVersionName={}", 
                    mode, guidanceValueObj.getValue(), programVersion.getName());
            return guidanceValueObj.getValue();
            
        } catch (IllegalArgumentException e) {
            log.error("[GET-GUIDANCE-VALUE] CRITICAL: GuidanceMode '{}' không map được sang GuidanceModeValue enum, programVersionId={}", 
                    mode, programVersion.getId());
            throw new IllegalStateException(
                    String.format("GuidanceMode '%s' không hợp lệ hoặc không được hỗ trợ trong hệ thống.", mode), e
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

        log.debug("[DECIDE-STATUS] Retrieved assignment, assignmentId={}, currentStatus={}, mode={}",
                assignmentId, assignment.getStatus(), assignment.getMode());

        if (assignment.getStatus() != AssignmentStatus.PENDING 
                && assignment.getStatus() != AssignmentStatus.APPROVED 
                && assignment.getStatus() != AssignmentStatus.REJECTED) {
            log.warn("[DECIDE-STATUS] Cannot decide assignment with status={}, assignmentId={}",
                    assignment.getStatus(), assignmentId);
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

        AssignmentStatus oldStatus = assignment.getStatus();
        boolean requestedApproval = updateRequest.getStatus() == AssignmentStatus.APPROVED;
        boolean isRejection = updateRequest.getStatus() == AssignmentStatus.REJECTED;
        boolean wasApproved = oldStatus == AssignmentStatus.APPROVED;
        
        ApprovalResultResponse approvalResult = null;
        boolean canApprove = false;
        
        if (requestedApproval) {
            approvalResult = preApproveAssignment(assignment, cohortId, instructorInfo, true);
            canApprove = approvalResult.isApproved();
            
            log.info("[DECIDE-STATUS] Pre-approval result, assignmentId={}, canApprove={}, reason={}, addValue={}",
                    assignmentId, canApprove, approvalResult.getReason(), approvalResult.getAddValue());
            
            if (!canApprove) {
                log.warn("[DECIDE-STATUS] Cannot approve - constraints not met, assignmentId={}, reason={}",
                        assignmentId, approvalResult.getReason());
            }
        } else {
            log.info("[DECIDE-STATUS] Rejection requested by admin, assignmentId={}", assignmentId);
        }

        InstructorAssignmentUpdateRequest req = new InstructorAssignmentUpdateRequest();
        req.setStatus(requestedApproval ? 
                (canApprove ? AssignmentStatus.APPROVED : AssignmentStatus.REJECTED) : 
                AssignmentStatus.REJECTED);
        req.setMode(
                updateRequest.getMode() != null
                        ? updateRequest.getMode()
                        : assignment.getMode()
        );
        req.setUpdatedBy(updateRequest.getUpdatedBy());
        
        if (requestedApproval && !canApprove) {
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

        if (requestedApproval && canApprove) {
            try {
                log.info("[DECIDE-STATUS] About to increment instructor count: instructorId={}, addValue={}, isDoctoral={}, assignmentMode={}",
                        assignment.getInstructorId(), approvalResult.getAddValue(), approvalResult.isDoctoral(), assignment.getMode());
                
                grpcUtil.incrementInstructorStudentCount(
                        assignment.getInstructorId(),
                        approvalResult.getAddValue(),
                        approvalResult.isDoctoral()
                );
                log.info("[DECIDE-STATUS] Successfully incremented instructor count, instructorId={}, addValue={}, isDoctoral={}",
                        assignment.getInstructorId(), approvalResult.getAddValue(), approvalResult.isDoctoral());
                
                if (!approvalResult.isDoctoral() && 
                    (assignment.getMode() == GuidanceMode.INTERNAL_INSTRUCTOR || 
                     assignment.getMode() == GuidanceMode.EXTERNAL_INSTRUCTOR)) {
                    rebalanceSameTypeInstructorCounts(
                            assignment.getStudentId(), 
                            assignment.getMode(), 
                            assignment.getId(),
                            approvalResult.isDoctoral()
                    );
                }
            } catch (Exception e) {
                log.error("[DECIDE-STATUS] Failed to increment instructor count, instructorId={}, addValue={}, isDoctoral={}, error={}",
                        assignment.getInstructorId(), approvalResult.getAddValue(), approvalResult.isDoctoral(), e.getMessage(), e);
                throw new RuntimeException("Failed to update instructor student count", e);
            }
        } else if (isRejection && wasApproved) {
            try {
                var cohort = cohortRepository.findById(cohortId)
                        .orElseThrow(() -> new ResourceNotFoundException("Cohort", "id", cohortId));
                String programVersionId = cohort.getProgramVersionInfo().get(0).getProgramVersionId();
                var programVersion = programVersionRepository.findById(programVersionId)
                        .orElseThrow(() -> new ResourceNotFoundException("ProgramVersion", "id", programVersionId));
                boolean isDoctoral = programVersion.getDegreeLevel() == DegreeLevel.DOCTORAL;
                
                double decrementValue = getGuidanceValueFromProgramOrDefault(programVersion, assignment.getMode(), isDoctoral);
                
                if (!isDoctoral && (assignment.getMode() == GuidanceMode.INTERNAL_INSTRUCTOR || 
                                    assignment.getMode() == GuidanceMode.EXTERNAL_INSTRUCTOR)) {
                    decrementValue = calculateCurrentInstructorValue(
                            assignment.getStudentId(), 
                            assignment.getMode(), 
                            assignment.getId(),
                            programVersion
                    );
                }
                
                log.info("[DECIDE-STATUS] Reverting approved assignment, instructorId={}, decrementValue={}, isDoctoral={}",
                        assignment.getInstructorId(), decrementValue, isDoctoral);
                
                grpcUtil.incrementInstructorStudentCount(
                        assignment.getInstructorId(),
                        -decrementValue,
                        isDoctoral
                );
                
                if (!isDoctoral && (assignment.getMode() == GuidanceMode.INTERNAL_INSTRUCTOR || 
                                    assignment.getMode() == GuidanceMode.EXTERNAL_INSTRUCTOR)) {
                    rebalanceAfterRemoval(
                            assignment.getStudentId(), 
                            assignment.getMode(), 
                            assignment.getId(),
                            isDoctoral
                    );
                }
                
                log.info("[DECIDE-STATUS] Successfully reverted approved assignment");
            } catch (Exception e) {
                log.error("[DECIDE-STATUS] Failed to revert instructor count, error={}", e.getMessage(), e);
                throw new RuntimeException("Failed to revert instructor student count", e);
            }
        }

        boolean finalApproved = req.getStatus() == AssignmentStatus.APPROVED;
        log.info("[DECIDE-STATUS] Decision process completed, assignmentId={}, finalStatus={}, approved={}",
                assignmentId, req.getStatus(), finalApproved);
        return finalApproved;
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
        
        if (assignment.getStatus() == null) {
            assignment.setStatus(AssignmentStatus.PENDING);
        }
        
        if (assignment.getHistories() == null) {
            assignment.setHistories(new ArrayList<>());
        }
        
        AssignmentHistory history = new AssignmentHistory();
        history.setAction(ActionType.CREATED);
        history.setActorId(request.getStudentId());
        history.setNote("Đăng ký mới");
        history.setCreatedAt(Instant.now());
        assignment.getHistories().add(history);
        
        log.debug("[BUILD-NEW-ASSIGNMENT] Created assignment with status={}, mode={}", 
                assignment.getStatus(), assignment.getMode());
        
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
                
                // Rebalance các instructor cùng loại đã được APPROVED trước đó (chỉ cho Master)
                if (!approvalResult.isDoctoral() && 
                    (assignment.getMode() == GuidanceMode.INTERNAL_INSTRUCTOR || 
                     assignment.getMode() == GuidanceMode.EXTERNAL_INSTRUCTOR)) {
                    rebalanceSameTypeInstructorCounts(
                            assignment.getStudentId(), 
                            assignment.getMode(), 
                            assignment.getId(),
                            approvalResult.isDoctoral()
                    );
                }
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
        if (assignment.getHistories() == null) {
            assignment.setHistories(new ArrayList<>());
        }
        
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

    @Override
    @Transactional
    public BulkAssignmentResultResponse bulkCreateAndApprove(BulkInstructorAssignmentRequest request) {
        log.info("[BULK-CREATE-AND-APPROVE] Starting bulk assignment, totalStudents={}, actorId={}, autoApprove={}", 
                request.getAssignments().size(), request.getActorId(), request.isAutoApprove());

        BulkAssignmentResultResponse response = BulkAssignmentResultResponse.builder()
                .totalRequested(request.getAssignments().size())
                .build();

        for (StudentInstructorPairRequest pair : request.getAssignments()) {
            try {
                AssignmentResultResponse result = processStudentAssignment(pair, request);
                response.addResult(result);
            } catch (Exception e) {
                log.error("[BULK-CREATE-AND-APPROVE] Failed to process student, studentId={}, error={}", 
                        pair.getStudentId(), e.getMessage());
                response.addResult(AssignmentResultResponse.failed(
                        pair.getStudentId(), 
                        "", 
                        "Lỗi: " + e.getMessage()
                ));
            }
        }

        log.info("[BULK-CREATE-AND-APPROVE] Completed, totalRequested={}, successCount={}, failedCount={}", 
                response.getTotalRequested(), response.getSuccessCount(), response.getFailedCount());

        return response;
    }

    private AssignmentResultResponse processStudentAssignment(
            StudentInstructorPairRequest pair, 
            BulkInstructorAssignmentRequest request) {
        
        log.info("[PROCESS-STUDENT-ASSIGNMENT] Processing student, studentId={}, instructorCount={}, isUpdate={}", 
                pair.getStudentId(), pair.getInstructors().size(), pair.isUpdate());
        
        log.info("[PROCESS-STUDENT-ASSIGNMENT] Pair object details: studentId={}, instructors={}, isUpdate={}", 
                pair.getStudentId(), 
                pair.getInstructors().stream().map(i -> i.getInstructorId()).collect(Collectors.toList()),
                pair.isUpdate());

        FetcherUserByIdResponse studentInfo = fetchUserById(pair.getStudentId());
        String studentName = studentInfo.getFullName();
        String cohortId = studentInfo.getCohortId();

        // If this is an update, replace old assignments
        if (pair.isUpdate()) {
            return replaceStudentAssignments(pair, request, studentName, cohortId);
        }

        // Otherwise, create new assignments
        List<InstructorAssignmentResponse> createdAssignments = new ArrayList<>();

        for (InstructorAssignmentDetailRequest detail : pair.getInstructors()) {
            try {
                // Create assignment without pre-approval validation for bulk operations
                InstructorAssignmentCreateRequest createReq = new InstructorAssignmentCreateRequest();
                createReq.setStudentId(pair.getStudentId());
                createReq.setInstructorId(detail.getInstructorId());
                createReq.setMode(detail.getMode());

                // Use createWithoutPreApproval to avoid double validation
                InstructorAssignmentResponse assignment = createWithoutPreApproval(createReq);
                
                if (request.isAutoApprove()) {
                    InstructorAssignmentUpdateRequest updateReq = new InstructorAssignmentUpdateRequest();
                    updateReq.setStatus(AssignmentStatus.APPROVED);
                    updateReq.setMode(detail.getMode());
                    updateReq.setUpdatedBy(request.getActorId());
                    updateReq.setNote(request.getNote());
                    
                    boolean approved = decideAndUpdateStatus(assignment.getId(), updateReq);
                    
                    if (approved) {
                        assignment = findById(assignment.getId());
                    }
                }
                
                createdAssignments.add(assignment);
                
                log.debug("[PROCESS-STUDENT-ASSIGNMENT] Created assignment, studentId={}, instructorId={}, assignmentId={}", 
                        pair.getStudentId(), detail.getInstructorId(), assignment.getId());
                
            } catch (Exception e) {
                log.error("[PROCESS-STUDENT-ASSIGNMENT] Failed to create assignment, studentId={}, instructorId={}, error={}", 
                        pair.getStudentId(), detail.getInstructorId(), e.getMessage());
                throw new ValidationException(
                        String.format("Không thể phân công cho %s: %s", studentName, e.getMessage())
                );
            }
        }

        return AssignmentResultResponse.success(pair.getStudentId(), studentName, createdAssignments);
    }

    private AssignmentResultResponse replaceStudentAssignments(
            StudentInstructorPairRequest pair,
            BulkInstructorAssignmentRequest request,
            String studentName,
            String cohortId) {
        
        log.info("[REPLACE-STUDENT-ASSIGNMENTS] Replacing assignments for studentId={}, newInstructorCount={}", 
                pair.getStudentId(), pair.getInstructors().size());

        List<InstructorAssignment> existingAssignments = instructorAssignmentRepository
                .findByStudentId(pair.getStudentId())
                .stream()
                .filter(a -> ACTIVE_STATUSES.contains(a.getStatus()))
                .collect(Collectors.toList());

        log.info("[REPLACE-STUDENT-ASSIGNMENTS] Found {} active assignments to replace", existingAssignments.size());

        var cohort = cohortRepository.findById(cohortId)
                .orElseThrow(() -> new ResourceNotFoundException("Cohort", "id", cohortId));
        
        String programVersionId = cohort.getProgramVersionInfo().get(0).getProgramVersionId();
        var programVersion = programVersionRepository.findById(programVersionId)
                .orElseThrow(() -> new ResourceNotFoundException("ProgramVersion", "id", programVersionId));
        
        boolean isDoctoral = programVersion.getDegreeLevel() == DegreeLevel.DOCTORAL;

        for (InstructorAssignment oldAssignment : existingAssignments) {
            try {
                double oldAddValue = getGuidanceValueFromProgramOrDefault(
                        programVersion,
                        oldAssignment.getMode(),
                        isDoctoral
                );
                
                if (!isDoctoral && (oldAssignment.getMode() == GuidanceMode.INTERNAL_INSTRUCTOR 
                        || oldAssignment.getMode() == GuidanceMode.EXTERNAL_INSTRUCTOR)) {
                    oldAddValue = adjustMasterInstructorValue(
                            pair.getStudentId(),
                            oldAssignment.getMode(),
                            oldAddValue,
                            programVersion
                    );
                }

                grpcUtil.incrementInstructorStudentCount(
                        oldAssignment.getInstructorId(),
                        -oldAddValue,
                        isDoctoral
                );
                
                log.info("[REPLACE-STUDENT-ASSIGNMENTS] Decremented instructor count, instructorId={}, oldAddValue={}, isDoctoral={}",
                        oldAssignment.getInstructorId(), oldAddValue, isDoctoral);

                oldAssignment.setStatus(AssignmentStatus.REPLACED);
                addHistoryToAssignment(
                        oldAssignment,
                        ActionType.ENDED,
                        request.getActorId(),
                        "Đã thay thế bởi người hướng dẫn mới"
                );
                instructorAssignmentRepository.save(oldAssignment);

                log.info("[REPLACE-STUDENT-ASSIGNMENTS] Marked assignment as REPLACED, assignmentId={}", 
                        oldAssignment.getId());
                
            } catch (Exception e) {
                log.error("[REPLACE-STUDENT-ASSIGNMENTS] Failed to process old assignment, assignmentId={}, error={}",
                        oldAssignment.getId(), e.getMessage());
                throw new ValidationException(
                        String.format("Không thể thay thế phân công cũ cho %s: %s", studentName, e.getMessage())
                );
            }
        }

        // Ensure old assignments are saved before creating new ones
        log.info("[REPLACE-STUDENT-ASSIGNMENTS] Old assignments marked as REPLACED, now creating new ones");

        // Step 2: Create new assignments
        List<InstructorAssignmentResponse> newAssignments = new ArrayList<>();

        for (InstructorAssignmentDetailRequest detail : pair.getInstructors()) {
            try {
                InstructorAssignmentCreateRequest createReq = new InstructorAssignmentCreateRequest();
                createReq.setStudentId(pair.getStudentId());
                createReq.setInstructorId(detail.getInstructorId());
                createReq.setMode(detail.getMode());

                InstructorAssignmentResponse assignment = createWithoutPreApprovalForReplace(createReq);
                
                if (request.isAutoApprove()) {
                    InstructorAssignmentUpdateRequest updateReq = new InstructorAssignmentUpdateRequest();
                    updateReq.setStatus(AssignmentStatus.APPROVED);
                    updateReq.setMode(detail.getMode());
                    updateReq.setUpdatedBy(request.getActorId());
                    updateReq.setNote("Thay thế người hướng dẫn");
                    
                    boolean approved = decideAndUpdateStatus(assignment.getId(), updateReq);
                    
                    if (approved) {
                        assignment = findById(assignment.getId());
                    }
                }
                
                newAssignments.add(assignment);
                
                log.info("[REPLACE-STUDENT-ASSIGNMENTS] Created new assignment, studentId={}, instructorId={}, assignmentId={}",
                        pair.getStudentId(), detail.getInstructorId(), assignment.getId());
                
            } catch (Exception e) {
                log.error("[REPLACE-STUDENT-ASSIGNMENTS] Failed to create new assignment, studentId={}, instructorId={}, error={}",
                        pair.getStudentId(), detail.getInstructorId(), e.getMessage());
                throw new ValidationException(
                        String.format("Không thể tạo phân công mới cho %s: %s", studentName, e.getMessage())
                );
            }
        }

        log.info("[REPLACE-STUDENT-ASSIGNMENTS] Successfully replaced assignments for studentId={}, oldCount={}, newCount={}",
                pair.getStudentId(), existingAssignments.size(), newAssignments.size());

        return AssignmentResultResponse.success(pair.getStudentId(), studentName, newAssignments);
    }

    private InstructorAssignmentResponse createWithoutPreApproval(InstructorAssignmentCreateRequest request) {
        log.info("[CREATE-WITHOUT-PRE-APPROVAL] studentId={}, instructorId={}", request.getStudentId(), request.getInstructorId());

        validateNoActiveAssignment(request.getStudentId(), request.getInstructorId());
        
        InstructorAssignment assignment = buildNewAssignment(request);
        InstructorAssignment savedAssignment = instructorAssignmentRepository.save(assignment);
        
        try {
            studentRegistrationService.addInstructorAssignmentToStudent(
                    request.getStudentId(), 
                    savedAssignment.getId(),
                    request.getRegistrationPeriodId()
            );
        } catch (Exception e) {
            log.warn("[CREATE-WITHOUT-PRE-APPROVAL] Failed to update student registration, studentId={}, assignmentId={}, error={}", 
                    request.getStudentId(), savedAssignment.getId(), e.getMessage());
        }
        
        log.info("[CREATE-WITHOUT-PRE-APPROVAL] Created successfully, assignmentId={}", savedAssignment.getId());
        return instructorAssignmentMapper.toResponse(savedAssignment);
    }

    private InstructorAssignmentResponse createWithoutPreApprovalForReplace(InstructorAssignmentCreateRequest request) {
        log.info("[CREATE-FOR-REPLACE] studentId={}, instructorId={}", request.getStudentId(), request.getInstructorId());

        InstructorAssignment assignment = buildNewAssignment(request);
        InstructorAssignment savedAssignment = instructorAssignmentRepository.save(assignment);
        
        try {
            studentRegistrationService.addInstructorAssignmentToStudent(
                    request.getStudentId(), 
                    savedAssignment.getId(),
                    request.getRegistrationPeriodId()
            );
        } catch (Exception e) {
            log.warn("[CREATE-FOR-REPLACE] Failed to update student registration, studentId={}, assignmentId={}, error={}", 
                    request.getStudentId(), savedAssignment.getId(), e.getMessage());
        }
        
        log.info("[CREATE-FOR-REPLACE] Created successfully, assignmentId={}", savedAssignment.getId());
        return instructorAssignmentMapper.toResponse(savedAssignment);
    }

    @Override
    @Transactional
    public void markAssignmentsAsOfficial(List<String> studentIds, String actorId) {
        log.info("[MARK-ASSIGNMENTS-OFFICIAL] Marking assignments as OFFICIAL for {} students, actorId={}", 
                studentIds.size(), actorId);
        
        if (studentIds == null || studentIds.isEmpty()) {
            log.warn("[MARK-ASSIGNMENTS-OFFICIAL] No students provided");
            return;
        }
        
        int updatedCount = 0;
        for (String studentId : studentIds) {
            try {
                List<InstructorAssignment> assignments = instructorAssignmentRepository.findByStudentId(studentId);
                
                for (InstructorAssignment assignment : assignments) {
                    // Only update APPROVED assignments
                    if (assignment.getStatus() == AssignmentStatus.APPROVED) {
                        assignment.setStatus(AssignmentStatus.OFFICIAL);
                        addHistoryToAssignment(assignment, ActionType.APPROVED, actorId, 
                                "Chuyển sang trạng thái chính thức sau quyết định phê duyệt");
                        instructorAssignmentRepository.save(assignment);
                        updatedCount++;
                        
                        log.debug("[MARK-ASSIGNMENTS-OFFICIAL] Updated assignment to OFFICIAL, assignmentId={}, studentId={}, instructorId={}", 
                                assignment.getId(), studentId, assignment.getInstructorId());
                    }
                }
                
            } catch (Exception e) {
                log.error("[MARK-ASSIGNMENTS-OFFICIAL] Error updating assignments for studentId={}, error={}", 
                        studentId, e.getMessage());
            }
        }
        
        log.info("[MARK-ASSIGNMENTS-OFFICIAL] Successfully updated {} assignments", updatedCount);
    }

    @Override
    @Transactional
    public void endAssignmentsAndDecrementCounts(List<String> studentIds, String actorId) {
        log.info("[END-ASSIGNMENTS] Ending assignments and decrementing counts for {} students, actorId={}", 
                studentIds.size(), actorId);
        
        if (studentIds == null || studentIds.isEmpty()) {
            log.warn("[END-ASSIGNMENTS] No students provided");
            return;
        }
        
        int updatedCount = 0;
        int decrementedCount = 0;
        
        for (String studentId : studentIds) {
            try {
                List<InstructorAssignment> assignments = instructorAssignmentRepository.findByStudentId(studentId);
                
                FetcherUserByIdResponse studentInfo = fetchUserById(studentId);
                String cohortId = studentInfo.getCohortId();
                
                var cohortOpt = cohortRepository.findById(cohortId);
                if (cohortOpt.isEmpty()) {
                    log.warn("[END-ASSIGNMENTS] Cohort not found for studentId={}, cohortId={}", studentId, cohortId);
                    continue;
                }
                
                var cohort = cohortOpt.get();
                if (cohort.getProgramVersionInfo() == null || cohort.getProgramVersionInfo().isEmpty()) {
                    log.warn("[END-ASSIGNMENTS] No program version info for cohortId={}", cohortId);
                    continue;
                }
                
                String programVersionId = cohort.getProgramVersionInfo().get(0).getProgramVersionId();
                var programVersionOpt = programVersionRepository.findById(programVersionId);
                if (programVersionOpt.isEmpty()) {
                    log.warn("[END-ASSIGNMENTS] Program version not found, programVersionId={}", programVersionId);
                    continue;
                }
                
                var programVersion = programVersionOpt.get();
                boolean isDoctoral = programVersion.getDegreeLevel() == DegreeLevel.DOCTORAL;
                
                for (InstructorAssignment assignment : assignments) {
                    if (assignment.getStatus() == AssignmentStatus.OFFICIAL || 
                        assignment.getStatus() == AssignmentStatus.APPROVED) {
                        
                        try {
                            double guidanceValue = getGuidanceValueFromProgramOrDefault(
                                    programVersion,
                                    assignment.getMode(),
                                    isDoctoral
                            );
                            
                            if (!isDoctoral && (assignment.getMode() == GuidanceMode.INTERNAL_INSTRUCTOR 
                                    || assignment.getMode() == GuidanceMode.EXTERNAL_INSTRUCTOR)) {
                                guidanceValue = adjustMasterInstructorValue(
                                        studentId,
                                        assignment.getMode(),
                                        guidanceValue,
                                        programVersion
                                );
                            }
                            
                            grpcUtil.incrementInstructorStudentCount(
                                    assignment.getInstructorId(),
                                    -guidanceValue,
                                    isDoctoral
                            );
                            
                            decrementedCount++;
                            log.info("[END-ASSIGNMENTS] Decremented instructor count, instructorId={}, guidanceValue={}, isDoctoral={}", 
                                    assignment.getInstructorId(), guidanceValue, isDoctoral);
                            
                        } catch (Exception e) {
                            log.error("[END-ASSIGNMENTS] Error decrementing count for instructorId={}, assignmentId={}, error={}", 
                                    assignment.getInstructorId(), assignment.getId(), e.getMessage());
                        }
                        
                        assignment.setStatus(AssignmentStatus.ENDED);
                        addHistoryToAssignment(assignment, ActionType.ENDED, actorId, 
                                "Kết thúc hướng dẫn sau quyết định bảo vệ");
                        instructorAssignmentRepository.save(assignment);
                        updatedCount++;
                        
                        log.debug("[END-ASSIGNMENTS] Ended assignment, assignmentId={}, studentId={}, instructorId={}", 
                                assignment.getId(), studentId, assignment.getInstructorId());
                    }
                }
                
            } catch (Exception e) {
                log.error("[END-ASSIGNMENTS] Error processing studentId={}, error={}", 
                        studentId, e.getMessage());
            }
        }
        
        log.info("[END-ASSIGNMENTS] Successfully ended {} assignments and decremented {} instructor counts", 
                updatedCount, decrementedCount);
    }

    private enum Role {STUDENT, INSTRUCTOR, BOTH}
}