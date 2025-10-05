package vn.fit.iuh.thesis_service.controllers.registration;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.devh.boot.grpc.client.inject.GrpcClient;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.lang.Nullable;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import vn.fit.iuh.thesis_service.constants.AppConstants;
import vn.fit.iuh.thesis_service.dtos.request.registration.InstructorAppendInstructorsToPeriodRequest;
import vn.fit.iuh.thesis_service.dtos.request.registration.InstructorRegistrationPeriodCreateRequest;
import vn.fit.iuh.thesis_service.dtos.request.registration.InstructorRegistrationPeriodUpdateRequest;
import vn.fit.iuh.thesis_service.dtos.request.registration.InstructorRemoveInstructorsToPeriodRequest;
import vn.fit.iuh.thesis_service.dtos.response.academic.PaginationResponse;
import vn.fit.iuh.thesis_service.dtos.response.registration.*;
import vn.fit.iuh.thesis_service.services.registration.InstructorRegistrationPeriodService;
import vn.iuh.grpc.StudentServiceGrpc;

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
    @GrpcClient("identity-service")
    private StudentServiceGrpc.StudentServiceBlockingStub studentServiceBlockingStub;

    @GetMapping("/hello")
    public ResponseEntity<String> getFaculty(@AuthenticationPrincipal Jwt principal) {
        String facultyId = principal.getClaim("facultyId");
        return ResponseEntity.ok("Faculty ID: " + facultyId);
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

    @PostMapping
    public ResponseEntity<InstructorRegistrationPeriodCreateResponse> createInstructorRegistrationPeriodForMaster(
            @RequestBody InstructorRegistrationPeriodCreateRequest request) {

        InstructorRegistrationPeriodCreateResponse response = instructorRegistrationPeriodService
                .createInstructorRegistrationPeriodForMaster(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }


    @GetMapping("/{id}")
    public ResponseEntity<InstructorRegistrationPeriodFindByIdResponse> findById(@PathVariable String id,
                                                                                 @RequestParam(defaultValue = "1") int page,
                                                                                 @RequestParam(defaultValue = "10") int size) {
        InstructorRegistrationPeriodFindByIdResponse response = instructorRegistrationPeriodService.findById(id, page, size);
        return ResponseEntity.ok(response);
    }


    @PostMapping("/appendInstructorsToPeriod")
    public ResponseEntity<InstructorRegistrationPeriodCreateResponse> appendInstructorsToPeriod(
            @RequestBody InstructorAppendInstructorsToPeriodRequest request) {
        log.info("ID: {}", request.getId());
        InstructorRegistrationPeriodCreateResponse response = instructorRegistrationPeriodService
                .appendInstructorsToPeriod(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @DeleteMapping("/removeInstructorsFromPeriod")
    public ResponseEntity<Void> removeInstructorsFromPeriod(
            @RequestBody InstructorRemoveInstructorsToPeriodRequest request) {
        log.info("ID: {}", request.getId());
        instructorRegistrationPeriodService.removeInstructorsFromPeriod(request);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/latest-active")
    public ResponseEntity<SupervisorAssignmentPeriodResponse> getLatestActivePeriod() {
        return ResponseEntity.ok(instructorRegistrationPeriodService.getLatestActivePeriodByFaculty());
    }

    @PutMapping()
    public ResponseEntity<InstructorRegistrationPeriodUpdateResponse> updatePeriod(
            @Valid
            @RequestBody InstructorRegistrationPeriodUpdateRequest request) {
        log.info("Updating period with ID: {}", request.getId());
        InstructorRegistrationPeriodUpdateResponse response = instructorRegistrationPeriodService.updatePeriod(request);
        return ResponseEntity.ok(response);
    }


    @GetMapping("/{id}/supervisors")
    public ResponseEntity<PaginationResponse<SupervisorSummaryResponse>> getSupervisorsWithStudentCountsByPeriod(
            @PathVariable("id") String periodId,
            @RequestParam(defaultValue = AppConstants.PAGE_NUMBER) int page,
            @RequestParam(defaultValue = AppConstants.PAGE_SIZE) int size
    ) {
        return ResponseEntity.ok(
                instructorRegistrationPeriodService.getSupervisorsWithStudentCountsByPeriod(periodId, page, size)
        );
    }
}
