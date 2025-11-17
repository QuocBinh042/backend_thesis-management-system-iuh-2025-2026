package vn.fit.iuh.thesis_service.controllers.registration;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import vn.fit.iuh.thesis_service.constants.AppConstants;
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
import vn.fit.iuh.thesis_service.dtos.response.registration.StudentRegistrationInstructorDetailResponse;
import vn.fit.iuh.thesis_service.services.registration.InstructorRegistrationPeriodService;

import java.util.List;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file InstructorRegistrationPeriodController.java
 * @date 6/27/2025 4:57 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */

@Slf4j
@RestController
@RequestMapping("/instructor-registration-periods")
@RequiredArgsConstructor
public class InstructorRegistrationPeriodController {
    private final InstructorRegistrationPeriodService instructorRegistrationPeriodService;

    @PostMapping
    public ResponseEntity<InstructorRegistrationPeriodCreateResponse> create(
            @RequestBody InstructorRegistrationPeriodCreateRequest request) {
        InstructorRegistrationPeriodCreateResponse response = instructorRegistrationPeriodService
                .create(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PutMapping("/{id}")
    public ResponseEntity<InstructorRegistrationPeriodUpdateResponse> update(
            @PathVariable String id,
            @Valid @RequestBody InstructorRegistrationPeriodUpdateRequest request) {
        log.info("Updating period with ID: {}", id);
        InstructorRegistrationPeriodUpdateResponse response = instructorRegistrationPeriodService.update(id, request);
        return ResponseEntity.ok(response);
    }

    @GetMapping
    public ResponseEntity<PaginationResponse<InstructorRegistrationPeriodResponse>> findByMajorAndCohort(
            @RequestParam(name = "page", defaultValue = AppConstants.PAGE_NUMBER) int page,
            @RequestParam(name = "pageSize", defaultValue = AppConstants.PAGE_SIZE) int pageSize,
            @RequestParam(name = "sortBy", defaultValue = "startDate") String sortBy,
            @RequestParam(name = "sortDir", defaultValue = "desc") String sortDir,
            @RequestParam(name = "majorId") String majorId,
            @RequestParam(name = "cohortId") String cohortId
    ) {
        return ResponseEntity.ok(
                instructorRegistrationPeriodService.findByMajorAndCohort(page, pageSize, sortBy, sortDir, majorId, cohortId)
        );
    }

    @GetMapping("/select-options")
    public ResponseEntity<List<InstructorRegistrationPeriodSelectOptionsResponse>> findSelectOptionsByMajorAndCohort(
            @RequestParam(name = "majorId") String majorId,
            @RequestParam(name = "cohortId") String cohortId
    ) {
        return ResponseEntity.ok(
                instructorRegistrationPeriodService.findSelectOptionsByMajorAndCohort(majorId, cohortId)
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<InstructorAssignmentPeriodResponse> findById(@PathVariable String id,
                                                                       @RequestParam(name = "page", defaultValue = "1") int page,
                                                                       @RequestParam(name = "size", defaultValue = "10") int size) {
        InstructorAssignmentPeriodResponse response = instructorRegistrationPeriodService.findById(id, page, size);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/latest-active")
    public ResponseEntity<InstructorAssignmentPeriodResponse> getLatestActivePeriod(
            @RequestParam(name = "majorId") String majorId,
            @RequestParam(name = "cohortId") String cohortId
    ) {
        return ResponseEntity.ok(instructorRegistrationPeriodService.getLatestActivePeriodByMajorAndCohort(majorId, cohortId));
    }

    @GetMapping("/{id}/students")
    public ResponseEntity<List<String>> getStudentsByPeriodId(@PathVariable("id") String periodId) {
        return ResponseEntity.ok(instructorRegistrationPeriodService.getStudentsByPeriodId(periodId));
    }

    @GetMapping("/{id}/student-details")
    public ResponseEntity<PaginationResponse<StudentRegistrationInstructorDetailResponse>> getStudentDetailsByPeriodId(
            @PathVariable("id") String periodId,
            @RequestParam(name = "page", defaultValue = AppConstants.PAGE_NUMBER) int page,
            @RequestParam(name = "pageSize", defaultValue = AppConstants.PAGE_SIZE) int pageSize
    ) {
        return ResponseEntity.ok(instructorRegistrationPeriodService.getStudentDetailsByPeriodId(periodId, page, pageSize));
    }

    @GetMapping("/{id}/student-assignments")
    public ResponseEntity<PaginationResponse<StudentRegistrationInstructorDetailResponse>> getStudentAssignmentsByPeriodId(
            @PathVariable("id") String periodId,
            @RequestParam(name = "page", defaultValue = AppConstants.PAGE_NUMBER) int page,
            @RequestParam(name = "pageSize", defaultValue = AppConstants.PAGE_SIZE) int pageSize
    ) {
        log.info("[API] Getting student assignments for period id={}, page={}, pageSize={}", periodId, page, pageSize);
        return ResponseEntity.ok(instructorRegistrationPeriodService.getStudentAssignmentsByPeriodId(periodId, page, pageSize));
    }

    @PostMapping("/{id}/students")
    public ResponseEntity<Void> appendStudentsToPeriod(@PathVariable String id, @RequestBody InstructorAppendStudentsToPeriodRequest request) {
        instructorRegistrationPeriodService.appendStudentsToPeriod(id, request);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }

    @DeleteMapping("/{id}/students")
    public ResponseEntity<Void> removeStudentsFromPeriod(@PathVariable String id, @RequestBody InstructorRemoveStudentsFromPeriodRequest request) {
        instructorRegistrationPeriodService.removeStudentsFromPeriod(id, request);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }

    @PostMapping("/{id}/instructors")
    public ResponseEntity<Void> appendInstructorsToPeriod(
            @PathVariable String id,
            @RequestBody InstructorAppendInstructorsToPeriodRequest request) {
        instructorRegistrationPeriodService.appendInstructorsToPeriod(id, request);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }

    @DeleteMapping("/{id}/instructors")
    public ResponseEntity<Void> removeInstructorsFromPeriod(
            @PathVariable String id,
            @RequestBody InstructorRemoveInstructorsToPeriodRequest request) {
        instructorRegistrationPeriodService.removeInstructorsFromPeriod(id, request);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/student-instructor-approvals")
    public ResponseEntity<PaginationResponse<StudentInstructorApprovalResponse>> getStudentInstructorApprovals(
            @PathVariable("id") String id,
            @RequestParam(name = "page", defaultValue = "1") int page,
            @RequestParam(name = "pageSize", defaultValue = "12") int pageSize,
            @RequestParam(name = "search", required = false) String search) {
        return ResponseEntity.ok(instructorRegistrationPeriodService
                .getStudentInstructorApprovalsById(id, page, pageSize, search));
    }

    @GetMapping("/{id}/student-topic-approvals")
    public ResponseEntity<PaginationResponse<StudentTopicApprovalResponse>> getStudentTopicApprovals(
            @PathVariable("id") String id,
            @RequestParam(name = "page", defaultValue = "1") int page,
            @RequestParam(name = "pageSize", defaultValue = "12") int pageSize,
            @RequestParam(name = "search", required = false) String search) {
        return ResponseEntity.ok(instructorRegistrationPeriodService
                .getStudentTopicApprovalsById(id, page, pageSize, search));
    }

    @GetMapping("/{id}/student-assign-topic-instructor")
    public ResponseEntity<PaginationResponse<StudentAssignTopicInstructorResponse>> getStudentAssignTopicInstructor(
            @PathVariable("id") String id,
            @RequestParam(name = "page", defaultValue = "1") int page,
            @RequestParam(name = "pageSize", defaultValue = "12") int pageSize,
            @RequestParam(name = "search", required = false) String search) {
        return ResponseEntity.ok(instructorRegistrationPeriodService
                .getStudentAssignTopicInstructorById(id, page, pageSize, search));
    }

}
