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
import vn.fit.iuh.thesis_service.dtos.request.registration.SupervisorAppendInstructorsToPeriodRequest;
import vn.fit.iuh.thesis_service.dtos.request.registration.SupervisorRegistrationPeriodCreateRequest;
import vn.fit.iuh.thesis_service.dtos.request.registration.SupervisorRegistrationPeriodUpdateRequest;
import vn.fit.iuh.thesis_service.dtos.request.registration.SupervisorRemoveInstructorsToPeriodRequest;
import vn.fit.iuh.thesis_service.dtos.response.academic.PaginationResponse;
import vn.fit.iuh.thesis_service.dtos.response.registration.*;
import vn.fit.iuh.thesis_service.services.registration.SupervisorRegistrationPeriodService;
import vn.iuh.grpc.FetcherUserByIdRequest;
import vn.iuh.grpc.FetcherUserByIdResponse;
import vn.iuh.grpc.StudentServiceGrpc;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file SupervisorRegistrationPeriodController.java
 * @date 6/27/2025 4:57 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */

@Slf4j
@RestController
@RequestMapping("/supervisor-registration-periods")
@RequiredArgsConstructor
public class SupervisorRegistrationPeriodController {
    private final SupervisorRegistrationPeriodService supervisorRegistrationPeriodService;
    @GrpcClient("identity-service")
    private StudentServiceGrpc.StudentServiceBlockingStub studentServiceBlockingStub;

    @GetMapping("/hello")
    public ResponseEntity<String> getFaculty(@AuthenticationPrincipal Jwt principal) {
        String facultyId = principal.getClaim("facultyId");
        return ResponseEntity.ok("Faculty ID: " + facultyId);
    }


    @GetMapping
    public ResponseEntity<PaginationResponse<SupervisorRegistrationPeriodResponse>> findAll(
            @AuthenticationPrincipal Jwt principal,
            @RequestParam(defaultValue = AppConstants.PAGE_NUMBER) int page,
            @RequestParam(defaultValue = AppConstants.PAGE_SIZE) int pageSize,
            @RequestParam(defaultValue = "startDate") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir
    ) {
        String sub = principal.getSubject();
        String facultyId = null;
        if (sub != null && !sub.isBlank()) {
            log.info("Fetching user by ID: {}", sub);
            FetcherUserByIdRequest getUserByIdRequest = FetcherUserByIdRequest.newBuilder()
                    .setId(sub)
                    .build();
            FetcherUserByIdResponse userResponse = studentServiceBlockingStub.fetcherUserById(getUserByIdRequest);
            facultyId = userResponse.getFacultyId();
        }

        return ResponseEntity.ok(
                supervisorRegistrationPeriodService.findAll(page, pageSize, sortBy, sortDir, facultyId)
        );
    }

    @PostMapping
    public ResponseEntity<SupervisorRegistrationPeriodCreateResponse> createInstructorRegistrationPeriodForMaster(
            @AuthenticationPrincipal Jwt principal,
            @RequestBody SupervisorRegistrationPeriodCreateRequest request) {

        String sub = principal.getSubject();
        String facultyId = null;

        if (sub != null && !sub.isBlank()) {
            log.info("Fetching user by ID: {}", sub);
            FetcherUserByIdRequest getUserByIdRequest = FetcherUserByIdRequest.newBuilder()
                    .setId(sub)
                    .build();
            FetcherUserByIdResponse userResponse = studentServiceBlockingStub.fetcherUserById(getUserByIdRequest);
            log.info("userResponse: {}", userResponse.getFullName());
            facultyId = userResponse.getFacultyId();
        }

        SupervisorRegistrationPeriodCreateResponse response = supervisorRegistrationPeriodService
                .createInstructorRegistrationPeriodForMaster(request, facultyId);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }


    @GetMapping("/{id}")
    public ResponseEntity<SupervisorRegistrationPeriodFindByIdResponse> findById(@PathVariable String id,
                                                                                 @RequestParam(defaultValue = "1") int page,
                                                                                 @RequestParam(defaultValue = "10") int size) {
        SupervisorRegistrationPeriodFindByIdResponse response = supervisorRegistrationPeriodService.findById(id, page, size);
        return ResponseEntity.ok(response);
    }


    @PostMapping("/appendInstructorsToPeriod")
    public ResponseEntity<SupervisorRegistrationPeriodCreateResponse> appendInstructorsToPeriod(
            @RequestBody SupervisorAppendInstructorsToPeriodRequest request) {
        log.info("ID: {}", request.getId());
        SupervisorRegistrationPeriodCreateResponse response = supervisorRegistrationPeriodService
                .appendInstructorsToPeriod(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @DeleteMapping("/removeInstructorsFromPeriod")
    public ResponseEntity<Void> removeInstructorsFromPeriod(
            @RequestBody SupervisorRemoveInstructorsToPeriodRequest request) {
        log.info("ID: {}", request.getId());
        supervisorRegistrationPeriodService.removeInstructorsFromPeriod(request);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/latest-active")
    public ResponseEntity<SupervisorAssignmentPeriodResponse> getLatestActivePeriod(@RequestParam(value = "facultyId", required = false) @Nullable String facultyId) {
        return ResponseEntity.ok(supervisorRegistrationPeriodService.getLatestActivePeriodByFaculty(facultyId));
    }

    @PutMapping()
    public ResponseEntity<SupervisorRegistrationPeriodUpdateResponse> updatePeriod(
            @Valid
            @RequestBody SupervisorRegistrationPeriodUpdateRequest request) {
        log.info("Updating period with ID: {}", request.getId());
        SupervisorRegistrationPeriodUpdateResponse response = supervisorRegistrationPeriodService.updatePeriod(request);
        return ResponseEntity.ok(response);
    }


    @GetMapping("/{id}/supervisors")
    public ResponseEntity<PaginationResponse<SupervisorSummaryResponse>> getSupervisorsWithStudentCountsByPeriod(
            @PathVariable("id") String periodId,
            @RequestParam(defaultValue = AppConstants.PAGE_NUMBER) int page,
            @RequestParam(defaultValue = AppConstants.PAGE_SIZE) int size
    ) {
        return ResponseEntity.ok(
                supervisorRegistrationPeriodService.getSupervisorsWithStudentCountsByPeriod(periodId, page, size)
        );
    }
} 