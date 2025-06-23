package vn.fit.iuh.thesis_service.controllers;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import vn.fit.iuh.thesis_service.constants.AppConstants;
import vn.fit.iuh.thesis_service.dtos.request.ProgramRequest;
import vn.fit.iuh.thesis_service.dtos.request.ProgramSelectOptionsByProgramEntriesAndCohortIdRequest;
import vn.fit.iuh.thesis_service.dtos.response.PaginationResponse;
import vn.fit.iuh.thesis_service.dtos.response.ProgramResponse;
import vn.fit.iuh.thesis_service.dtos.response.ProgramSelectAllResponse;
import vn.fit.iuh.thesis_service.dtos.response.ProgramSelectOptionsByProgramEntriesAndCohortIdResponse;
import vn.fit.iuh.thesis_service.services.ProgramService;

import java.util.List;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file ProgramController.java
 * @date 6/4/2025 12:48 AM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@RestController
@RequestMapping("/programs")
@RequiredArgsConstructor
public class ProgramController {
    private final ProgramService programService;

    @PostMapping
    public ResponseEntity<ProgramResponse> create(@RequestBody ProgramRequest request) {
        return ResponseEntity.ok(programService.create(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ProgramResponse> update(@PathVariable String id, @RequestBody ProgramRequest request) {
        return ResponseEntity.ok(programService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable String id) {
        programService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProgramResponse> findById(@PathVariable String id) {
        return ResponseEntity.ok(programService.findById(id));
    }

    @GetMapping
    public ResponseEntity<PaginationResponse<ProgramResponse>> findAll(
            @RequestParam(defaultValue = AppConstants.PAGE_NUMBER) int page,
            @RequestParam(defaultValue = AppConstants.PAGE_SIZE) int pageSize) {
        return ResponseEntity.ok(programService.findAll(page, pageSize));
    }

    @GetMapping("/degree-level/{degreeLevel}")
    public ResponseEntity<PaginationResponse<ProgramResponse>> findByDegreeLevel(
            @PathVariable String degreeLevel,
            @RequestParam(defaultValue = AppConstants.PAGE_NUMBER) int page,
            @RequestParam(defaultValue = AppConstants.PAGE_SIZE) int pageSize) {
        return ResponseEntity.ok(programService.findByDegreeLevel(degreeLevel, page, pageSize));
    }


    @GetMapping("/select-all")
    public ResponseEntity<List<ProgramSelectAllResponse>> findAllSelectAll() {
        return ResponseEntity.ok(programService.findAllSelectAll());
    }

    @GetMapping("/select-all/{majorId}")
    public ResponseEntity<List<ProgramSelectAllResponse>> findAllBySelectAllAndMajorId(@PathVariable String majorId) {
        return ResponseEntity.ok(programService.findAllBySelectAllAndMajorId(majorId));
    }

    @PostMapping("/select-all-by-cohort-and-program-entry")
    public ResponseEntity<List<ProgramSelectOptionsByProgramEntriesAndCohortIdResponse>> findAllByCohortIdAndProgramEntry(
            @RequestBody ProgramSelectOptionsByProgramEntriesAndCohortIdRequest programEntry) {
        return ResponseEntity.ok(programService.findSelectOptionsByProgramEntriesAndCohortId(programEntry));
    }

}



