package vn.fit.iuh.thesis_service.controllers.academic;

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
import vn.fit.iuh.thesis_service.dtos.response.common.DeleteResponse;
import vn.fit.iuh.thesis_service.dtos.response.common.PaginationResponse;
import vn.fit.iuh.thesis_service.services.academic.CohortService;

import java.util.List;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file CohortController.java
 * @date 6/8/2025 5:09 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */

@Slf4j
@RestController
@RequestMapping("/cohorts")
@RequiredArgsConstructor
public class CohortController {

    private final CohortService cohortService;

    @PostMapping
    public ResponseEntity<CohortCreateResponse> create(@Valid @RequestBody CohortCreateRequest request) {
        CohortCreateResponse response = cohortService.create(request);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}")
    public ResponseEntity<CohortResponse> update(@PathVariable("id") String id,
                                                 @RequestBody CohortRequest request) {
        CohortResponse response = cohortService.update(id, request);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<DeleteResponse> delete(@PathVariable("id") String id) {
        DeleteResponse response = cohortService.delete(id);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<CohortResponse> findById(@PathVariable("id") String id) {
        CohortResponse response = cohortService.findById(id);
        return ResponseEntity.ok(response);
    }

    @GetMapping
    public ResponseEntity<PaginationResponse<CohortResponse>> findAll(
            @RequestParam(defaultValue = AppConstants.PAGE_NUMBER) int page,
            @RequestParam(defaultValue = AppConstants.PAGE_SIZE) int pageSize) {
        PaginationResponse<CohortResponse> response = cohortService.findAll(page, pageSize);
        return ResponseEntity.ok(response);
    }


    @GetMapping("/{cohortId}/programs")
    public ResponseEntity<ProgramFindByCohortResponse> getProgramsByCohortId(@PathVariable String cohortId) {
        ProgramFindByCohortResponse response = cohortService.findByProgramByCohortId(cohortId);
        return ResponseEntity.ok(response);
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
        PaginationResponse<CohortResponse> response = cohortService.search(
                intakeFrom, intakeTo, degreeLevel, status, page, pageSize
        );
        return ResponseEntity.ok(response);
    }

    @GetMapping("/select-options")
    public ResponseEntity<List<CohortSelectAllOptionResponse>> selectAllOptions() {
        List<CohortSelectAllOptionResponse> options = cohortService.selectAllOptions();
        return ResponseEntity.ok(options);
    }

    @PutMapping("/{cohortId}/stages/{stageKey}/timing")
    public ResponseEntity<CohortStageTimingsResponse> updateStageTiming(
            @PathVariable("cohortId") String cohortId,
            @PathVariable("stageKey") String stageKey,
            @RequestBody @Valid UpdateStageTimingRequest request
    ) {
        CohortStageTimingsResponse result = cohortService.updateStageTiming(cohortId, stageKey, request);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/search/name")
    public ResponseEntity<List<CohortFindByNameResponse>> findByName(
            @RequestParam("name") String name
    ) {
        var request = new CohortFindByNameRequest();
        request.setName(name);
        List<CohortFindByNameResponse> result = cohortService.findByName(request);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/degree-level/{degreeLevel}")
    public ResponseEntity<PaginationResponse<CohortFindByDegreeLevelResponse>> findByDegreeLevel(
            @PathVariable("degreeLevel") DegreeLevel degreeLevel,
            @RequestParam(defaultValue = AppConstants.PAGE_NUMBER) int page,
            @RequestParam(defaultValue = AppConstants.PAGE_SIZE) int pageSize) {
        PaginationResponse<CohortFindByDegreeLevelResponse> result = cohortService.findByDegreeLevel(degreeLevel, page, pageSize);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/{cohortId}/stage-timings")
    public ResponseEntity<CohortStageTimingsResponse> getStageTimings(@PathVariable("cohortId") String cohortId) {
        CohortStageTimingsResponse response = cohortService.getStageTimings(cohortId);
        return ResponseEntity.ok(response);
    }
}