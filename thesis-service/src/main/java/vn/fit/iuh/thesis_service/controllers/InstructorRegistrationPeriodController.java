package vn.fit.iuh.thesis_service.controllers;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import vn.fit.iuh.thesis_service.constants.AppConstants;
import vn.fit.iuh.thesis_service.dtos.request.InstructorAppendInstructorsToPeriodRequest;
import vn.fit.iuh.thesis_service.dtos.request.InstructorRegistrationPeriodCreateRequest;
import vn.fit.iuh.thesis_service.dtos.request.InstructorRemoveInstructorsToPeriodRequest;
import vn.fit.iuh.thesis_service.dtos.response.InstructorRegistrationPeriodCreateResponse;
import vn.fit.iuh.thesis_service.dtos.response.InstructorRegistrationPeriodFindByIdResponse;
import vn.fit.iuh.thesis_service.dtos.response.InstructorRegistrationPeriodResponse;
import vn.fit.iuh.thesis_service.dtos.response.PaginationResponse;
import vn.fit.iuh.thesis_service.dtos.response.*;
import vn.fit.iuh.thesis_service.services.InstructorRegistrationPeriodService;
import org.springframework.lang.Nullable;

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

    @GetMapping("/hello")
    public ResponseEntity<String> getFaculty(@AuthenticationPrincipal Jwt principal) {
        String facultyId = principal.getClaim("facultyId");
        return ResponseEntity.ok("Faculty ID: " + facultyId);
    }


    @GetMapping
    public ResponseEntity<PaginationResponse<InstructorRegistrationPeriodResponse>> findAll(
            @AuthenticationPrincipal Jwt principal,
            @RequestParam(defaultValue = AppConstants.PAGE_NUMBER) int page,
            @RequestParam(defaultValue = AppConstants.PAGE_SIZE) int pageSize,
            @RequestParam(defaultValue = "startDate") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir
    ) {
        String facultyId = principal.getClaim("facultyId");

        return ResponseEntity.ok(
                instructorRegistrationPeriodService.findAll(page, pageSize, sortBy, sortDir, facultyId)
        );
    }


    @PostMapping()
    public ResponseEntity<InstructorRegistrationPeriodCreateResponse> createInstructorRegistrationPeriodForMaster(
            @AuthenticationPrincipal Jwt principal,
            @RequestBody InstructorRegistrationPeriodCreateRequest request) {
        String facultyId = request.getFacultyId();
        if (facultyId == null || facultyId.isBlank()) {
            facultyId = principal.getClaim("facultyId");
        }
        InstructorRegistrationPeriodCreateResponse response = instructorRegistrationPeriodService
                .createInstructorRegistrationPeriodForMaster(request, facultyId);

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


//    @GetMapping("/latest-active")
//    public ResponseEntity<InstructorRegistrationPeriodResponse> getLatestActivePeriod(@RequestParam(value = "facultyId", required = false) @Nullable String facultyId) {
//        return ResponseEntity.ok(instructorRegistrationPeriodService.getLatestActivePeriodByFaculty(facultyId));
//    }

    @GetMapping("/latest-active")
    public ResponseEntity<InstructorAssignmentPeriodResponse> getLatestActivePeriod2(@RequestParam(value = "facultyId", required = false) @Nullable String facultyId) {
        return ResponseEntity.ok(instructorRegistrationPeriodService.getLatestActivePeriodByFaculty(facultyId));
    }
}
