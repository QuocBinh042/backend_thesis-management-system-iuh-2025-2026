package vn.fit.iuh.thesis_service.controllers;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import vn.fit.iuh.thesis_service.constants.AppConstants;
import vn.fit.iuh.thesis_service.dtos.request.InstituteStaffRequest;
import vn.fit.iuh.thesis_service.dtos.response.InstituteStaffResponse;
import vn.fit.iuh.thesis_service.dtos.response.PaginationResponse;
import vn.fit.iuh.thesis_service.services.InstituteStaffService;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file InstituteStaffController.java
 * @date 6/11/2025 3:11 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/institute-staff")
public class InstituteStaffController {
    private final InstituteStaffService instituteStaffService;

    @PostMapping
    public ResponseEntity<InstituteStaffResponse> create(@Valid @RequestBody InstituteStaffRequest request) {
        log.info("Creating new institute staff with userId: {}", request.getUserId());
        return ResponseEntity.ok(instituteStaffService.create(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<InstituteStaffResponse> update(
            @PathVariable String id,
            @Valid @RequestBody InstituteStaffRequest request) {
        log.info("Updating institute staff with id: {}", id);
        return ResponseEntity.ok(instituteStaffService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable String id) {
        log.info("Deleting institute staff with id: {}", id);
        instituteStaffService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}")
    public ResponseEntity<InstituteStaffResponse> findById(@PathVariable String id) {
        log.info("Finding institute staff with id: {}", id);
        return ResponseEntity.ok(instituteStaffService.findById(id));
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<InstituteStaffResponse> findByUserId(@PathVariable String userId) {
        log.info("Finding institute staff with userId: {}", userId);
        return ResponseEntity.ok(instituteStaffService.findByUserId(userId));
    }

    @GetMapping
    public ResponseEntity<PaginationResponse<InstituteStaffResponse>> findAll(
            @RequestParam(defaultValue = AppConstants.PAGE_NUMBER) int page,
            @RequestParam(defaultValue = AppConstants.PAGE_SIZE) int pageSize) {
        log.info("Finding all institute staff with page: {}, size: {}", page, pageSize);
        return ResponseEntity.ok(instituteStaffService.findAll(page, pageSize));
    }

    @GetMapping("/institute/{instituteName}")
    public ResponseEntity<PaginationResponse<InstituteStaffResponse>> findByInstituteName(
            @PathVariable String instituteName,
            @RequestParam(defaultValue = AppConstants.PAGE_NUMBER) int page,
            @RequestParam(defaultValue = AppConstants.PAGE_SIZE) int pageSize) {
        log.info("Finding institute staff for institute: {}", instituteName);
        return ResponseEntity.ok(instituteStaffService.findByInstituteName(instituteName, page, pageSize));
    }
}
