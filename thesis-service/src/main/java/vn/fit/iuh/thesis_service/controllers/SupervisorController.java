package vn.fit.iuh.thesis_service.controllers;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import vn.fit.iuh.thesis_service.constants.AppConstants;
import vn.fit.iuh.thesis_service.dtos.request.SupervisorRequest;
import vn.fit.iuh.thesis_service.dtos.response.SupervisorResponse;
import vn.fit.iuh.thesis_service.dtos.response.PaginationResponse;
import vn.fit.iuh.thesis_service.services.SupervisorService;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file SupervisorController.java
 * @date 6/11/2025 3:11 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/supervisors")
public class SupervisorController {
    private final SupervisorService supervisorService;

    @PostMapping
    public ResponseEntity<SupervisorResponse> create(@Valid @RequestBody SupervisorRequest request) {
        log.info("Creating new supervisor with userId: {}", request.getUserId());
        return ResponseEntity.ok(supervisorService.create(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<SupervisorResponse> update(
            @PathVariable String id,
            @Valid @RequestBody SupervisorRequest request) {
        log.info("Updating supervisor with id: {}", id);
        return ResponseEntity.ok(supervisorService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable String id) {
        log.info("Deleting supervisor with id: {}", id);
        supervisorService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}")
    public ResponseEntity<SupervisorResponse> findById(@PathVariable String id) {
        log.info("Finding supervisor with id: {}", id);
        return ResponseEntity.ok(supervisorService.findById(id));
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<SupervisorResponse> findByUserId(@PathVariable String userId) {
        log.info("Finding supervisor with userId: {}", userId);
        return ResponseEntity.ok(supervisorService.findByUserId(userId));
    }

    @GetMapping
    public ResponseEntity<PaginationResponse<SupervisorResponse>> findAll(
            @RequestParam(defaultValue = AppConstants.PAGE_NUMBER) int page,
            @RequestParam(defaultValue = AppConstants.PAGE_SIZE) int pageSize) {
        log.info("Finding all supervisors with page: {}, size: {}", page, pageSize);
        return ResponseEntity.ok(supervisorService.findAll(page, pageSize));
    }

    @GetMapping("/department/{departmentId}")
    public ResponseEntity<PaginationResponse<SupervisorResponse>> findByDepartmentId(
            @PathVariable String departmentId,
            @RequestParam(defaultValue = AppConstants.PAGE_NUMBER) int page,
            @RequestParam(defaultValue = AppConstants.PAGE_SIZE) int pageSize) {
        log.info("Finding supervisors for department: {}", departmentId);
        return ResponseEntity.ok(supervisorService.findByDepartmentId(departmentId, page, pageSize));
    }

    @GetMapping("/major/{majorId}")
    public ResponseEntity<PaginationResponse<SupervisorResponse>> findByMajorId(
            @PathVariable String majorId,
            @RequestParam(defaultValue = AppConstants.PAGE_NUMBER) int page,
            @RequestParam(defaultValue = AppConstants.PAGE_SIZE) int pageSize) {
        log.info("Finding supervisors for major: {}", majorId);
        return ResponseEntity.ok(supervisorService.findByMajorId(majorId, page, pageSize));
    }

    @GetMapping("/internal/{isInternal}")
    public ResponseEntity<PaginationResponse<SupervisorResponse>> findByIsInternal(
            @PathVariable Boolean isInternal,
            @RequestParam(defaultValue = AppConstants.PAGE_NUMBER) int page,
            @RequestParam(defaultValue = AppConstants.PAGE_SIZE) int pageSize) {
        log.info("Finding supervisors with isInternal: {}", isInternal);
        return ResponseEntity.ok(supervisorService.findByIsInternal(isInternal, page, pageSize));
    }

    @GetMapping("/approved/{isApproved}")
    public ResponseEntity<PaginationResponse<SupervisorResponse>> findByIsApproved(
            @PathVariable Boolean isApproved,
            @RequestParam(defaultValue = AppConstants.PAGE_NUMBER) int page,
            @RequestParam(defaultValue = AppConstants.PAGE_SIZE) int pageSize) {
        log.info("Finding supervisors with isApproved: {}", isApproved);
        return ResponseEntity.ok(supervisorService.findByIsApproved(isApproved, page, pageSize));
    }
}
