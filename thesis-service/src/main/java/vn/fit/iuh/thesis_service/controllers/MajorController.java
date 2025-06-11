package vn.fit.iuh.thesis_service.controllers;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import vn.fit.iuh.thesis_service.dtos.request.MajorRequest;
import vn.fit.iuh.thesis_service.dtos.response.MajorResponse;
import vn.fit.iuh.thesis_service.services.MajorService;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file MajorController.java
 * @date 6/11/2025 3:11 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/majors")
public class MajorController {
    private final MajorService majorService;

    @PostMapping
    public ResponseEntity<MajorResponse> create(@Valid @RequestBody MajorRequest request) {
        log.info("Creating new major with code: {}", request.getCode());
        return ResponseEntity.ok(majorService.create(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<MajorResponse> update(
            @PathVariable String id,
            @Valid @RequestBody MajorRequest request) {
        log.info("Updating major with id: {}", id);
        return ResponseEntity.ok(majorService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable String id) {
        log.info("Deleting major with id: {}", id);
        majorService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}")
    public ResponseEntity<MajorResponse> findById(@PathVariable String id) {
        log.info("Finding major with id: {}", id);
        return ResponseEntity.ok(majorService.findById(id));
    }

    @GetMapping("/code/{code}")
    public ResponseEntity<MajorResponse> findByCode(@PathVariable String code) {
        log.info("Finding major with code: {}", code);
        return ResponseEntity.ok(majorService.findByCode(code));
    }

    @GetMapping
    public ResponseEntity<Page<MajorResponse>> findAll(Pageable pageable) {
        log.info("Finding all majors with page: {}, size: {}", pageable.getPageNumber(), pageable.getPageSize());
        return ResponseEntity.ok(majorService.findAll(pageable));
    }

    @GetMapping("/department/{departmentId}")
    public ResponseEntity<Page<MajorResponse>> findByDepartmentId(
            @PathVariable String departmentId,
            Pageable pageable) {
        log.info("Finding majors for department: {}", departmentId);
        return ResponseEntity.ok(majorService.findByDepartmentId(departmentId, pageable));
    }

    @GetMapping("/active/{isActive}")
    public ResponseEntity<Page<MajorResponse>> findByIsActive(
            @PathVariable Boolean isActive,
            Pageable pageable) {
        log.info("Finding majors with isActive: {}", isActive);
        return ResponseEntity.ok(majorService.findByIsActive(isActive, pageable));
    }

    @GetMapping("/search")
    public ResponseEntity<Page<MajorResponse>> search(
            @RequestParam String keyword,
            Pageable pageable) {
        log.info("Searching majors with keyword: {}", keyword);
        return ResponseEntity.ok(majorService.search(keyword, pageable));
    }
}
