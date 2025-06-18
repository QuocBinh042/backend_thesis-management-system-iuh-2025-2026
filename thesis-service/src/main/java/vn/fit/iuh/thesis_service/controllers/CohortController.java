package vn.fit.iuh.thesis_service.controllers;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file CohortController.java
 * @date 6/8/2025 5:09 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import vn.fit.iuh.thesis_service.constants.AppConstants;
import vn.fit.iuh.thesis_service.dtos.request.CohortRequest;
import vn.fit.iuh.thesis_service.dtos.response.CohortResponse;
import vn.fit.iuh.thesis_service.dtos.response.PaginationResponse;
import vn.fit.iuh.thesis_service.dtos.response.ProgramFindByCohortResponse;
import vn.fit.iuh.thesis_service.services.CohortService;

@RestController
@RequestMapping("/cohorts")
@RequiredArgsConstructor
public class CohortController {
    private final CohortService cohortService;

    @PostMapping
    public ResponseEntity<CohortResponse> create(@RequestBody CohortRequest request) {
        return ResponseEntity.ok(cohortService.create(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<CohortResponse> update(@PathVariable String id, @RequestBody CohortRequest request) {
        return ResponseEntity.ok(cohortService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable String id) {
        cohortService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}")
    public ResponseEntity<CohortResponse> findById(@PathVariable String id) {
        return ResponseEntity.ok(cohortService.findById(id));
    }

    @GetMapping
    public ResponseEntity<PaginationResponse<CohortResponse>> findAll(
            @RequestParam(defaultValue = AppConstants.PAGE_NUMBER) int page,
            @RequestParam(defaultValue = AppConstants.PAGE_SIZE) int pageSize) {
        return ResponseEntity.ok(cohortService.findAll(page, pageSize));
    }

    @GetMapping("/program-version/{programVersionId}")
    public ResponseEntity<PaginationResponse<CohortResponse>> findByProgramVersionId(
            @PathVariable String programVersionId,
            @RequestParam(defaultValue = AppConstants.PAGE_NUMBER) int page,
            @RequestParam(defaultValue = AppConstants.PAGE_SIZE) int pageSize) {
        return ResponseEntity.ok(cohortService.findByProgramVersionId(programVersionId, page, pageSize));
    }

    @GetMapping("/intake-year/{intakeYear}")
    public ResponseEntity<PaginationResponse<CohortResponse>> findByIntakeYear(
            @PathVariable Integer intakeYear,
            @RequestParam(defaultValue = AppConstants.PAGE_NUMBER) int page,
            @RequestParam(defaultValue = AppConstants.PAGE_SIZE) int pageSize) {
        return ResponseEntity.ok(cohortService.findByIntakeYear(intakeYear, page, pageSize));
    }


    @GetMapping("/findByProgramByCohortId/{cohortId}")
    public ResponseEntity<ProgramFindByCohortResponse> findByProgramByCohortId(@PathVariable String cohortId) {
        return ResponseEntity.ok(cohortService.findByProgramByCohortId(cohortId));
    }


}
