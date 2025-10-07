package vn.fit.iuh.thesis_service.controllers.registration;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import vn.fit.iuh.thesis_service.constants.AppConstants;
import vn.fit.iuh.thesis_service.dtos.request.registration.InstructorAppendInstructorsToPeriodRequest;
import vn.fit.iuh.thesis_service.dtos.request.registration.InstructorRegistrationPeriodCreateRequest;
import vn.fit.iuh.thesis_service.dtos.request.registration.InstructorRegistrationPeriodUpdateRequest;
import vn.fit.iuh.thesis_service.dtos.request.registration.InstructorRemoveInstructorsToPeriodRequest;
import vn.fit.iuh.thesis_service.dtos.request.registration.InstructorAppendStudentsToPeriodRequest;
import vn.fit.iuh.thesis_service.dtos.request.registration.InstructorRemoveStudentsFromPeriodRequest;
import vn.fit.iuh.thesis_service.dtos.response.academic.PaginationResponse;
import vn.fit.iuh.thesis_service.dtos.response.registration.*;
import vn.fit.iuh.thesis_service.dtos.response.registration.InstructorAssignmentPeriodResponse;
import vn.fit.iuh.thesis_service.dtos.response.user.InstructorInfoResponse;
import vn.fit.iuh.thesis_service.dtos.response.user.StudentInfoResponse;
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
    public ResponseEntity<InstructorRegistrationPeriodCreateResponse> createInstructorRegistrationPeriodForMaster(
            @RequestBody InstructorRegistrationPeriodCreateRequest request) {
        InstructorRegistrationPeriodCreateResponse response = instructorRegistrationPeriodService
                .createInstructorRegistrationPeriodForMaster(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PutMapping("/{id}")
    public ResponseEntity<InstructorRegistrationPeriodUpdateResponse> updatePeriod(
            @PathVariable String id,
            @Valid
            @RequestBody InstructorRegistrationPeriodUpdateRequest request) {
        log.info("Updating period with ID: {}", id);
        InstructorRegistrationPeriodUpdateResponse response = instructorRegistrationPeriodService.updatePeriod(id, request);
        return ResponseEntity.ok(response);
    }

    @GetMapping
    public ResponseEntity<PaginationResponse<InstructorRegistrationPeriodResponse>> findByMajorAndCohort(
            @RequestParam(defaultValue = AppConstants.PAGE_NUMBER) int page,
            @RequestParam(defaultValue = AppConstants.PAGE_SIZE) int pageSize,
            @RequestParam(defaultValue = "startDate") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir,
            @RequestParam String majorId,
            @RequestParam String cohortId
    ) {
        return ResponseEntity.ok(
                instructorRegistrationPeriodService.findByMajorAndCohort(page, pageSize, sortBy, sortDir, majorId, cohortId)
        );
    }

    @GetMapping("/select-options")
    public ResponseEntity<List<InstructorRegistrationPeriodSelectOptionsResponse>> findSelectOptionsByMajorAndCohort(
            @RequestParam String majorId,
            @RequestParam String cohortId
    ) {
        return ResponseEntity.ok(
                instructorRegistrationPeriodService.findSelectOptionsByMajorAndCohort(majorId, cohortId)
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<InstructorAssignmentPeriodResponse> findById(@PathVariable String id,
                                                                       @RequestParam(defaultValue = "1") int page,
                                                                       @RequestParam(defaultValue = "10") int size) {
        InstructorAssignmentPeriodResponse response = instructorRegistrationPeriodService.findById(id, page, size);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/latest-active")
    public ResponseEntity<InstructorAssignmentPeriodResponse> getLatestActivePeriod(
            @RequestParam(defaultValue = AppConstants.PAGE_NUMBER) int page,
            @RequestParam(defaultValue = AppConstants.PAGE_SIZE) int size
    ) {
        return ResponseEntity.ok(instructorRegistrationPeriodService.getLatestActivePeriodByFaculty(page, size));
    }

    @GetMapping("/{id}/students")
    public ResponseEntity<List<String>> getStudentsByPeriodId(@PathVariable("id") String periodId) {
        return ResponseEntity.ok(instructorRegistrationPeriodService.getStudentsByPeriodId(periodId));
    }

    @GetMapping("/{id}/students/details")
    public ResponseEntity<PaginationResponse<StudentInfoResponse>> getStudentDetailsByPeriodId(
            @PathVariable("id") String periodId,
            @RequestParam(defaultValue = AppConstants.PAGE_NUMBER) int page,
            @RequestParam(defaultValue = AppConstants.PAGE_SIZE) int pageSize
    ) {
        return ResponseEntity.ok(instructorRegistrationPeriodService.getStudentDetailsByPeriodId(periodId, page, pageSize));
    }

    @PostMapping("/{id}/students")
    public ResponseEntity<Void> appendStudentsToPeriod(@PathVariable String id, @RequestBody InstructorAppendStudentsToPeriodRequest request) {
        request.setId(id);
        instructorRegistrationPeriodService.appendStudentsToPeriod(request);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }

    @DeleteMapping("/{id}/students")
    public ResponseEntity<Void> removeStudentsFromPeriod(@PathVariable String id, @RequestBody InstructorRemoveStudentsFromPeriodRequest request) {
        request.setId(id);
        instructorRegistrationPeriodService.removeStudentsFromPeriod(request);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }

    @PostMapping("/{id}/instructors")
    public ResponseEntity<Void> appendInstructorsToPeriod(
            @PathVariable String id,
            @RequestBody InstructorAppendInstructorsToPeriodRequest request) {
        request.setId(id);
        instructorRegistrationPeriodService.appendInstructorsToPeriod(request);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }

    @DeleteMapping("/{id}/instructors")
    public ResponseEntity<Void> removeInstructorsFromPeriod(
            @PathVariable String id,
            @RequestBody InstructorRemoveInstructorsToPeriodRequest request) {
        request.setId(id);
        instructorRegistrationPeriodService.removeInstructorsFromPeriod(request);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/instructors")
    public ResponseEntity<PaginationResponse<InstructorInfoResponse>> getInstructorsWithStudentCountsByPeriod(
            @PathVariable("id") String periodId,
            @RequestParam(defaultValue = AppConstants.PAGE_NUMBER) int page,
            @RequestParam(defaultValue = AppConstants.PAGE_SIZE) int size
    ) {
        return ResponseEntity.ok(
                instructorRegistrationPeriodService.getSupervisorsWithStudentCountsByPeriod(periodId, page, size)
        );
    }

    @GetMapping("/hello")
    public ResponseEntity<String> getFaculty(@AuthenticationPrincipal Jwt principal) {
        String facultyId = principal.getClaim("facultyId");
        return ResponseEntity.ok("Faculty ID: " + facultyId);
    }
}
