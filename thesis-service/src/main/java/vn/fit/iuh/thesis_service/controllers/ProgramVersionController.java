package vn.fit.iuh.thesis_service.controllers;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file ProgramVersionController.java
 * @date 6/8/2025 5:09 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import vn.fit.iuh.thesis_service.constants.AppConstants;
import vn.fit.iuh.thesis_service.dtos.request.ProgramVersionRequest;
import vn.fit.iuh.thesis_service.dtos.response.PaginationResponse;
import vn.fit.iuh.thesis_service.dtos.response.ProgramVersionResponse;
import vn.fit.iuh.thesis_service.services.ProgramVersionService;

@RestController
@RequestMapping("/api/v1/program-versions")
@RequiredArgsConstructor
public class ProgramVersionController {
    private final ProgramVersionService programVersionService;

    @PostMapping
    public ResponseEntity<ProgramVersionResponse> create(@RequestBody ProgramVersionRequest request) {
        return ResponseEntity.ok(programVersionService.create(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ProgramVersionResponse> update(@PathVariable String id, @RequestBody ProgramVersionRequest request) {
        return ResponseEntity.ok(programVersionService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable String id) {
        programVersionService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProgramVersionResponse> findById(@PathVariable String id) {
        return ResponseEntity.ok(programVersionService.findById(id));
    }

    @GetMapping
    public ResponseEntity<PaginationResponse<ProgramVersionResponse>> findAll(
            @RequestParam(defaultValue = AppConstants.PAGE_NUMBER) int page,
            @RequestParam(defaultValue = AppConstants.PAGE_SIZE) int pageSize) {
        return ResponseEntity.ok(programVersionService.findAll(page, pageSize));
    }

    @GetMapping("/program/{programId}")
    public ResponseEntity<PaginationResponse<ProgramVersionResponse>> findByProgramId(
            @PathVariable String programId,
            @RequestParam(defaultValue = AppConstants.PAGE_NUMBER) int page,
            @RequestParam(defaultValue = AppConstants.PAGE_SIZE) int pageSize) {
        return ResponseEntity.ok(programVersionService.findByProgramId(programId, page, pageSize));
    }

    @GetMapping("/active")
    public ResponseEntity<PaginationResponse<ProgramVersionResponse>> findActiveVersions(
            @RequestParam(defaultValue = AppConstants.PAGE_NUMBER) int page,
            @RequestParam(defaultValue = AppConstants.PAGE_SIZE) int pageSize) {
        return ResponseEntity.ok(programVersionService.findActiveVersions(page, pageSize));
    }
}
