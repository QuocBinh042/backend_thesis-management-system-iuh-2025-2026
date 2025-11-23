package vn.fit.iuh.thesis_service.controllers.registration;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import vn.fit.iuh.thesis_service.constants.AppConstants;
import vn.fit.iuh.thesis_service.constants.enums.CommitteeType;
import vn.fit.iuh.thesis_service.constants.enums.MasterTrack;
import vn.fit.iuh.thesis_service.dtos.request.registration.CommitteeRegistrationPeriodCreateRequest;
import vn.fit.iuh.thesis_service.dtos.response.common.PaginationResponse;
import vn.fit.iuh.thesis_service.dtos.response.registration.ActiveCommitteePeriodResponse;
import vn.fit.iuh.thesis_service.dtos.response.registration.CommitteeApprovalDetailResponse;
import vn.fit.iuh.thesis_service.dtos.response.user.StudentInfoResponse;
import vn.fit.iuh.thesis_service.dtos.response.registration.CommitteeRegistrationPeriodCreateResponse;
import vn.fit.iuh.thesis_service.dtos.response.registration.CommitteeRegistrationPeriodResponse;
import vn.fit.iuh.thesis_service.dtos.response.registration.CommitteeRegistrationPeriodSelectOptionsResponse;
import vn.fit.iuh.thesis_service.dtos.response.registration.StudentApprovalDetailResponse;
import vn.fit.iuh.thesis_service.dtos.response.registration.StudentAssignTopicInstructorResponse;
import vn.fit.iuh.thesis_service.dtos.response.user.StudentRegistrationDetailResponse;
import vn.fit.iuh.thesis_service.services.registration.CommitteeRegistrationPeriodService;

import java.util.List;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file CommitteeRegistrationPeriodController.java
 * @date 9/7/2025 5:28 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */

@RestController
@RequestMapping("/committee-registration-periods")
@RequiredArgsConstructor
public class CommitteeRegistrationPeriodController {
    private final CommitteeRegistrationPeriodService committeeRegistrationPeriodService;

    @PostMapping
    public CommitteeRegistrationPeriodCreateResponse create(@RequestBody @Valid CommitteeRegistrationPeriodCreateRequest request) {
        return committeeRegistrationPeriodService.create(request);
    }

    @PutMapping("/{id}")
    public CommitteeRegistrationPeriodCreateResponse update(
            @PathVariable String id,
            @Valid @RequestBody CommitteeRegistrationPeriodCreateRequest request) {
        return committeeRegistrationPeriodService.update(id, request);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable String id) {
        committeeRegistrationPeriodService.delete(id);
    }

    @GetMapping("/{id}")
    public CommitteeRegistrationPeriodResponse findById(@PathVariable String id) {
        return committeeRegistrationPeriodService.findById(id);
    }

    @PostMapping("/{id}/students")
    public void addStudentToPeriod(
            @PathVariable String id,
            @RequestParam(name = "studentId") String studentId) {
        committeeRegistrationPeriodService.addStudentToPeriod(id, studentId);
    }

    @DeleteMapping("/{id}/students")
    public void removeStudentFromPeriod(@PathVariable String id,
                                        @RequestParam(name = "studentId") String studentId) {
        committeeRegistrationPeriodService.removeStudentFromPeriod(id, studentId);
    }

    @GetMapping
    public PaginationResponse<CommitteeRegistrationPeriodResponse> searchPeriods(
            @RequestParam(name = "page", defaultValue = AppConstants.PAGE_NUMBER) int page,
            @RequestParam(name = "pageSize", defaultValue = AppConstants.PAGE_SIZE) int pageSize,
            @RequestParam(name = "sortBy", defaultValue = "startDate") String sortBy,
            @RequestParam(name = "sortDir", defaultValue = "desc") String sortDir,
            @RequestParam(name = "majorId") String majorId,
            @RequestParam(name = "cohortId") String cohortId,
            @RequestParam(name = "type") CommitteeType type,
            @RequestParam(name = "masterTrack", required = false) MasterTrack masterTrack) {

        return committeeRegistrationPeriodService.searchPeriods(
                page, pageSize, sortBy, sortDir, majorId, cohortId, type, masterTrack);
    }

    @GetMapping("/{id}/students")
    public ResponseEntity<PaginationResponse<StudentInfoResponse>> getStudents(
            @PathVariable("id") String id,
            @RequestParam(name = "page", defaultValue = AppConstants.PAGE_NUMBER) int page,
            @RequestParam(name = "pageSize", defaultValue = AppConstants.PAGE_SIZE) int pageSize,
            @RequestParam(name = "search", required = false) String search
    ) {
        return ResponseEntity.ok(committeeRegistrationPeriodService.getStudents(id, page, pageSize, search));
    }

    @GetMapping("/select-options")
    public List<CommitteeRegistrationPeriodSelectOptionsResponse> findSelectOptionsByMajorAndCohort(
            @RequestParam(name = "majorId") String majorId,
            @RequestParam(name = "cohortId") String cohortId,
            @RequestParam(name = "type") CommitteeType type
    ) {
        return committeeRegistrationPeriodService.findSelectOptionsByMajorAndCohort(majorId, cohortId, type);
    }

    @GetMapping("/{id}/student-ids")
    public ResponseEntity<List<String>> getStudentIds(@PathVariable("id") String id) {
        return ResponseEntity.ok(committeeRegistrationPeriodService.getStudentIdsById(id));
    }

    @GetMapping("/{id}/student-details")
    public ResponseEntity<List<StudentRegistrationDetailResponse>> getStudentDetails(@PathVariable("id") String id) {
        return ResponseEntity.ok(committeeRegistrationPeriodService.getStudentDetailsById(id));
    }

    @GetMapping("/{id}/student-registrations")
    public ResponseEntity<PaginationResponse<StudentRegistrationDetailResponse>> getStudentRegistrationDetails(
            @PathVariable("id") String id,
            @RequestParam(name = "page", defaultValue = "1") int page,
            @RequestParam(name = "pageSize", defaultValue = "12") int pageSize,
            @RequestParam(name = "search", required = false) String search) {
        return ResponseEntity.ok(committeeRegistrationPeriodService
                .getStudentRegistrationDetailsById(id, page, pageSize, search));
    }

    @GetMapping("/{id}/available-student-registrations")
    public ResponseEntity<PaginationResponse<StudentRegistrationDetailResponse>> getAvailableStudentRegistrationDetails(
            @PathVariable("id") String id,
            @RequestParam(name = "excludeCommitteeId") String excludeCommitteeId,
            @RequestParam(name = "page", defaultValue = "1") int page,
            @RequestParam(name = "pageSize", defaultValue = "12") int pageSize,
            @RequestParam(name = "search", required = false) String search) {
        return ResponseEntity.ok(committeeRegistrationPeriodService
                .getAvailableStudentRegistrationDetailsById(id, excludeCommitteeId, page, pageSize, search));
    }

    @GetMapping("/{id}/student-approvals")
    public ResponseEntity<PaginationResponse<StudentApprovalDetailResponse>> getStudentApprovals(
            @PathVariable("id") String id,
            @RequestParam(name = "page", defaultValue = "1") int page,
            @RequestParam(name = "pageSize", defaultValue = "12") int pageSize,
            @RequestParam(name = "search", required = false) String search) {
        return ResponseEntity.ok(committeeRegistrationPeriodService.getStudentApprovalsById(id, page, pageSize, search));
    }

    @GetMapping("/active")
    public ResponseEntity<ActiveCommitteePeriodResponse> getActiveCommitteePeriod(
            @RequestParam(name = "type") CommitteeType type) {
        return ResponseEntity.ok(committeeRegistrationPeriodService.getActiveCommitteePeriodForCurrentStudent(type));
    }

    @GetMapping("/{id}/approvals")
    public ResponseEntity<PaginationResponse<CommitteeApprovalDetailResponse>> getCommitteeApprovals(
            @PathVariable("id") String id,
            @RequestParam(name = "page", defaultValue = "1") int page,
            @RequestParam(name = "pageSize", defaultValue = "12") int pageSize,
            @RequestParam(name = "search", required = false) String search) {
        return ResponseEntity.ok(committeeRegistrationPeriodService.getCommitteeApprovalsById(id, page, pageSize, search));
    }

    @GetMapping("/{id}/student-assign-topic-instructor")
    public ResponseEntity<PaginationResponse<StudentAssignTopicInstructorResponse>> getStudentAssignTopicInstructor(
            @PathVariable("id") String id,
            @RequestParam(name = "page", defaultValue = "1") int page,
            @RequestParam(name = "pageSize", defaultValue = "12") int pageSize,
            @RequestParam(name = "search", required = false) String search) {
        return ResponseEntity.ok(committeeRegistrationPeriodService
                .getStudentAssignTopicInstructorById(id, page, pageSize, search));
    }

    @GetMapping("/{id}/eligible-students")
    public ResponseEntity<PaginationResponse<StudentRegistrationDetailResponse>> getEligibleStudents(
            @PathVariable("id") String id,
            @RequestParam(name = "page", defaultValue = "1") int page,
            @RequestParam(name = "pageSize", defaultValue = "12") int pageSize,
            @RequestParam(name = "search", required = false) String search) {
        return ResponseEntity.ok(committeeRegistrationPeriodService
                .getEligibleStudentsByPeriodId(id, page, pageSize, search));
    }
}
