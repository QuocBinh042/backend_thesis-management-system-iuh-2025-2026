package vn.fit.iuh.thesis_service.controllers;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import vn.fit.iuh.thesis_service.dtos.request.ClassGroupRequest;
import vn.fit.iuh.thesis_service.dtos.response.ClassGroupResponse;
import vn.fit.iuh.thesis_service.services.ClassGroupService;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file ClassGroupController.java
 * @date 6/11/2025 3:11 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/class-groups")
public class ClassGroupController {
    private final ClassGroupService classGroupService;

    @PostMapping
    public ResponseEntity<ClassGroupResponse> create(@Valid @RequestBody ClassGroupRequest request) {
        log.info("Creating new class group with code: {}", request.getCode());
        return ResponseEntity.ok(classGroupService.create(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ClassGroupResponse> update(
            @PathVariable String id,
            @Valid @RequestBody ClassGroupRequest request) {
        log.info("Updating class group with id: {}", id);
        return ResponseEntity.ok(classGroupService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable String id) {
        log.info("Deleting class group with id: {}", id);
        classGroupService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}")
    public ResponseEntity<ClassGroupResponse> findById(@PathVariable String id) {
        log.info("Finding class group with id: {}", id);
        return ResponseEntity.ok(classGroupService.findById(id));
    }

    @GetMapping("/code/{code}")
    public ResponseEntity<ClassGroupResponse> findByCode(@PathVariable String code) {
        log.info("Finding class group with code: {}", code);
        return ResponseEntity.ok(classGroupService.findByCode(code));
    }

    @GetMapping
    public ResponseEntity<Page<ClassGroupResponse>> findAll(Pageable pageable) {
        log.info("Finding all class groups with page: {}, size: {}", pageable.getPageNumber(), pageable.getPageSize());
        return ResponseEntity.ok(classGroupService.findAll(pageable));
    }

    @GetMapping("/cohort/{cohortId}")
    public ResponseEntity<Page<ClassGroupResponse>> findByCohortId(
            @PathVariable String cohortId,
            Pageable pageable) {
        log.info("Finding class groups for cohort: {}", cohortId);
        return ResponseEntity.ok(classGroupService.findByCohortId(cohortId, pageable));
    }

    @GetMapping("/major/{majorId}")
    public ResponseEntity<Page<ClassGroupResponse>> findByMajorId(
            @PathVariable String majorId,
            Pageable pageable) {
        log.info("Finding class groups for major: {}", majorId);
        return ResponseEntity.ok(classGroupService.findByMajorId(majorId, pageable));
    }

    @GetMapping("/active/{isActive}")
    public ResponseEntity<Page<ClassGroupResponse>> findByIsActive(
            @PathVariable Boolean isActive,
            Pageable pageable) {
        log.info("Finding class groups with isActive: {}", isActive);
        return ResponseEntity.ok(classGroupService.findByIsActive(isActive, pageable));
    }

    @GetMapping("/search")
    public ResponseEntity<Page<ClassGroupResponse>> search(
            @RequestParam String keyword,
            Pageable pageable) {
        log.info("Searching class groups with keyword: {}", keyword);
        return ResponseEntity.ok(classGroupService.search(keyword, pageable));
    }
}
