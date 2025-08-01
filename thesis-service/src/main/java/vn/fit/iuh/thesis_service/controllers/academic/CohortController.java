package vn.fit.iuh.thesis_service.controllers.academic;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file CohortController.java
 * @date 6/8/2025 5:09 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import vn.fit.iuh.thesis_service.constants.AppConstants;
import vn.fit.iuh.thesis_service.constants.enums.CohortStatus;
import vn.fit.iuh.thesis_service.constants.enums.DegreeLevel;
import vn.fit.iuh.thesis_service.dtos.request.academic.CohortCreateRequest;
import vn.fit.iuh.thesis_service.dtos.request.academic.CohortFindByNameRequest;
import vn.fit.iuh.thesis_service.dtos.request.academic.CohortRequest;
import vn.fit.iuh.thesis_service.dtos.request.academic.UpdateStageTimingRequest;
import vn.fit.iuh.thesis_service.dtos.response.academic.*;
import vn.fit.iuh.thesis_service.services.academic.CohortService;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/cohorts")
@RequiredArgsConstructor
public class CohortController {

    private final CohortService cohortService;

    @PostMapping
    public ResponseEntity<CohortResponse> create(@Valid @RequestBody CohortCreateRequest request) {
        log.info("Creating new cohort with name: {}", request.getName());
        return ResponseEntity.ok(cohortService.create(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<CohortResponse> update(@PathVariable("id") String id,
                                                 @RequestBody CohortRequest request) {
        log.info("Updating cohort with id: {}", id);
        return ResponseEntity.ok(cohortService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable("id") String id) {
        log.info("Deleting cohort with id: {}", id);
        cohortService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}")
    public ResponseEntity<CohortResponse> findById(@PathVariable("id") String id) {
        log.info("Finding cohort with id: {}", id);
        return ResponseEntity.ok(cohortService.findById(id));
    }

    @GetMapping
    public ResponseEntity<PaginationResponse<CohortResponse>> findAll(
            @RequestParam(defaultValue = AppConstants.PAGE_NUMBER) int page,
            @RequestParam(defaultValue = AppConstants.PAGE_SIZE) int pageSize) {
        log.info("Finding all cohorts with page: {}, size: {}", page, pageSize);
        return ResponseEntity.ok(cohortService.findAll(page, pageSize));
    }

    @GetMapping("/intake-year/{intakeYear}")
    public ResponseEntity<PaginationResponse<CohortResponse>> findByIntakeYear(
            @PathVariable("intakeYear") Integer intakeYear,
            @RequestParam(defaultValue = AppConstants.PAGE_NUMBER) int page,
            @RequestParam(defaultValue = AppConstants.PAGE_SIZE) int pageSize) {
        log.info("Finding cohorts by intakeYear: {}", intakeYear);
        return ResponseEntity.ok(cohortService.findByIntakeYear(intakeYear, page, pageSize));
    }

    @GetMapping("/{cohortId}/programs")
    public ResponseEntity<ProgramFindByCohortResponse> getProgramsByCohortId(@PathVariable String cohortId) {
        log.info("Fetching programs of cohortId: {}", cohortId);
        return ResponseEntity.ok(cohortService.findByProgramByCohortId(cohortId));
    }

    @GetMapping("/search")
    public ResponseEntity<PaginationResponse<CohortResponse>> search(
            @RequestParam(required = false) Integer intakeFrom,
            @RequestParam(required = false) Integer intakeTo,
            @RequestParam(required = false) DegreeLevel degreeLevel,
            @RequestParam(required = false) CohortStatus status,
            @RequestParam(defaultValue = AppConstants.PAGE_NUMBER) int page,
            @RequestParam(defaultValue = AppConstants.PAGE_SIZE) int pageSize
    ) {
        log.info("Searching cohorts: intakeFrom={}, intakeTo={}, degreeLevel={}, status={}, page={}, size={}",
                intakeFrom, intakeTo, degreeLevel, status, page, pageSize);
        var result = cohortService.search(
                intakeFrom, intakeTo, degreeLevel, status, page, pageSize
        );
        return ResponseEntity.ok(result);
    }

    @GetMapping("/select-options")
    public ResponseEntity<List<CohortSelectAllOptionResponse>> selectAllOptions() {
        log.info("Fetching all cohort select options");
        List<CohortSelectAllOptionResponse> options = cohortService.selectAllOptions();
        return ResponseEntity.ok(options);
    }

    @PutMapping("/{cohortId}/stages/{stageKey}/timing")
    public ResponseEntity<CohortResponse> updateStageTiming(
            @PathVariable("cohortId") String cohortId,
            @PathVariable("stageKey") String stageKey,
            @RequestBody @Valid UpdateStageTimingRequest request
    ) {
        CohortResponse result = cohortService.updateStageTiming(cohortId, stageKey, request);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/search/name")
    public ResponseEntity<List<CohortFindByNameResponse>> findByName(
            @RequestParam("name") String name
    ) {
        log.info("Finding cohorts by name: {}", name);
        var request = new CohortFindByNameRequest();
        request.setName(name);
        List<CohortFindByNameResponse> result = cohortService.findByName(request);
        return ResponseEntity.ok(result);
    }
}
