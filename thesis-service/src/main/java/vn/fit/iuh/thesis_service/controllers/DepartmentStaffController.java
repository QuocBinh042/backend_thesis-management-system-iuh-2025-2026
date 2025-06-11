package vn.fit.iuh.thesis_service.controllers;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import vn.fit.iuh.thesis_service.dtos.request.DepartmentStaffRequest;
import vn.fit.iuh.thesis_service.dtos.response.DepartmentStaffResponse;
import vn.fit.iuh.thesis_service.services.DepartmentStaffService;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file DepartmentStaffController.java
 * @date 6/11/2025 3:11 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/department-staff")
public class DepartmentStaffController {
    private final DepartmentStaffService departmentStaffService;

    @PostMapping
    public ResponseEntity<DepartmentStaffResponse> create(@Valid @RequestBody DepartmentStaffRequest request) {
        log.info("Creating new department staff with userId: {}", request.getUserId());
        return ResponseEntity.ok(departmentStaffService.create(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<DepartmentStaffResponse> update(
            @PathVariable String id,
            @Valid @RequestBody DepartmentStaffRequest request) {
        log.info("Updating department staff with id: {}", id);
        return ResponseEntity.ok(departmentStaffService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable String id) {
        log.info("Deleting department staff with id: {}", id);
        departmentStaffService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}")
    public ResponseEntity<DepartmentStaffResponse> findById(@PathVariable String id) {
        log.info("Finding department staff with id: {}", id);
        return ResponseEntity.ok(departmentStaffService.findById(id));
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<DepartmentStaffResponse> findByUserId(@PathVariable String userId) {
        log.info("Finding department staff with userId: {}", userId);
        return ResponseEntity.ok(departmentStaffService.findByUserId(userId));
    }

    @GetMapping
    public ResponseEntity<Page<DepartmentStaffResponse>> findAll(Pageable pageable) {
        log.info("Finding all department staff with page: {}, size: {}", pageable.getPageNumber(), pageable.getPageSize());
        return ResponseEntity.ok(departmentStaffService.findAll(pageable));
    }

    @GetMapping("/department/{departmentId}")
    public ResponseEntity<Page<DepartmentStaffResponse>> findByDepartmentId(
            @PathVariable String departmentId,
            Pageable pageable) {
        log.info("Finding department staff for department: {}", departmentId);
        return ResponseEntity.ok(departmentStaffService.findByDepartmentId(departmentId, pageable));
    }

    @GetMapping("/active/{isActive}")
    public ResponseEntity<Page<DepartmentStaffResponse>> findByIsActive(
            @PathVariable Boolean isActive,
            Pageable pageable) {
        log.info("Finding department staff with isActive: {}", isActive);
        return ResponseEntity.ok(departmentStaffService.findByIsActive(isActive, pageable));
    }
}
