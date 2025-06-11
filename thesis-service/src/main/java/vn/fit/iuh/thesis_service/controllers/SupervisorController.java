package vn.fit.iuh.thesis_service.controllers;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import vn.fit.iuh.thesis_service.dtos.request.SupervisorRequest;
import vn.fit.iuh.thesis_service.dtos.response.SupervisorResponse;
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
@RequestMapping("/api/v1/supervisors")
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
    public ResponseEntity<Page<SupervisorResponse>> findAll(Pageable pageable) {
        log.info("Finding all supervisors with page: {}, size: {}", pageable.getPageNumber(), pageable.getPageSize());
        return ResponseEntity.ok(supervisorService.findAll(pageable));
    }

    @GetMapping("/department/{departmentId}")
    public ResponseEntity<Page<SupervisorResponse>> findByDepartmentId(
            @PathVariable String departmentId,
            Pageable pageable) {
        log.info("Finding supervisors for department: {}", departmentId);
        return ResponseEntity.ok(supervisorService.findByDepartmentId(departmentId, pageable));
    }

    @GetMapping("/major/{majorId}")
    public ResponseEntity<Page<SupervisorResponse>> findByMajorId(
            @PathVariable String majorId,
            Pageable pageable) {
        log.info("Finding supervisors for major: {}", majorId);
        return ResponseEntity.ok(supervisorService.findByMajorId(majorId, pageable));
    }

    @GetMapping("/internal/{isInternal}")
    public ResponseEntity<Page<SupervisorResponse>> findByIsInternal(
            @PathVariable Boolean isInternal,
            Pageable pageable) {
        log.info("Finding supervisors with isInternal: {}", isInternal);
        return ResponseEntity.ok(supervisorService.findByIsInternal(isInternal, pageable));
    }

    @GetMapping("/approved/{isApproved}")
    public ResponseEntity<Page<SupervisorResponse>> findByIsApproved(
            @PathVariable Boolean isApproved,
            Pageable pageable) {
        log.info("Finding supervisors with isApproved: {}", isApproved);
        return ResponseEntity.ok(supervisorService.findByIsApproved(isApproved, pageable));
    }
}
