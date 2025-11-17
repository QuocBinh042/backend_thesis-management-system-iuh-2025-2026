package vn.fit.iuh.thesis_service.controllers.academic;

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
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import vn.fit.iuh.thesis_service.constants.AppConstants;
import vn.fit.iuh.thesis_service.constants.enums.StageKey;
import vn.fit.iuh.thesis_service.dtos.request.academic.ProgramVersionRequest;
import vn.fit.iuh.thesis_service.dtos.response.common.PaginationResponse;
import vn.fit.iuh.thesis_service.dtos.response.academic.ProgramVersionListResponse;
import vn.fit.iuh.thesis_service.dtos.response.academic.ProgramVersionResponse;
import vn.fit.iuh.thesis_service.dtos.response.academic.ProgramVersionBasicResponse;
import vn.fit.iuh.thesis_service.dtos.response.academic.InstructorAssignmentRulesResponse;
import vn.fit.iuh.thesis_service.dtos.response.common.DeleteResponse;
import vn.fit.iuh.thesis_service.dtos.response.committee.CommitteeRulesResponse;
import vn.fit.iuh.thesis_service.services.academic.ProgramVersionService;

@RestController
@RequestMapping("/program-versions")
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
    public ResponseEntity<DeleteResponse> delete(@PathVariable String id) {
        DeleteResponse response = programVersionService.delete(id);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/degree-level/{degreeLevel}/search")
    public ResponseEntity<PaginationResponse<ProgramVersionBasicResponse>> findByDegreeLevelWithSearch(
            @PathVariable String degreeLevel,
            @RequestParam(name = "keyword", required = false) String keyword,
            @RequestParam(name = "page", defaultValue = AppConstants.PAGE_NUMBER) int page,
            @RequestParam(name = "pageSize", defaultValue = AppConstants.PAGE_SIZE) int pageSize) {
        return ResponseEntity.ok(programVersionService.findByDegreeLevelWithSearch(
                degreeLevel, keyword, page, pageSize));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProgramVersionResponse> findById(@PathVariable("id") String id) {
        ProgramVersionResponse response = programVersionService.findById(id);
        return ResponseEntity.ok(response);
    }

    @GetMapping
    public ResponseEntity<PaginationResponse<ProgramVersionListResponse>> findAll(
            @RequestParam(name = "page", defaultValue = AppConstants.PAGE_NUMBER) int page,
            @RequestParam(name = "pageSize", defaultValue = AppConstants.PAGE_SIZE) int pageSize) {
        return ResponseEntity.ok(programVersionService.findAll(page, pageSize));
    }

    @GetMapping("/active")
    public ResponseEntity<PaginationResponse<ProgramVersionResponse>> findActiveVersions(
            @RequestParam(name = "page", defaultValue = AppConstants.PAGE_NUMBER) int page,
            @RequestParam(name = "pageSize", defaultValue = AppConstants.PAGE_SIZE) int pageSize) {
        return ResponseEntity.ok(programVersionService.findActiveVersions(page, pageSize));
    }

    @GetMapping("/degree-level/{degreeLevel}")
    public ResponseEntity<PaginationResponse<ProgramVersionListResponse>> findByDegreeLevel(
            @PathVariable String degreeLevel,
            @RequestParam(name = "page", defaultValue = AppConstants.PAGE_NUMBER) int page,
            @RequestParam(name = "pageSize", defaultValue = AppConstants.PAGE_SIZE) int pageSize) {
        return ResponseEntity.ok(programVersionService.findByDegreeLevel(degreeLevel, page, pageSize));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<ProgramVersionResponse> updateStatus(
            @PathVariable String id,
            @RequestParam(name = "active") boolean active) {
        return ResponseEntity.ok(programVersionService.updateStatus(id, active));
    }

    @GetMapping("/cohort/{cohortId}/committee-rules")
    public ResponseEntity<CommitteeRulesResponse> getCommitteeRulesByCohort(
            @PathVariable String cohortId,
            @RequestParam(name = "stageKey") StageKey stageKey,
            @RequestParam(name = "track", required = false) String track) {
        CommitteeRulesResponse response = programVersionService.getCommitteeRulesByCohort(cohortId, stageKey, track);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/cohort/{cohortId}/instructor-assignment-rules")
    public ResponseEntity<InstructorAssignmentRulesResponse> getInstructorAssignmentRulesByCohort(
            @PathVariable String cohortId,
            @RequestParam(name = "track", required = false) String track) {
        InstructorAssignmentRulesResponse response = programVersionService.getInstructorAssignmentRulesByCohort(cohortId, track);
        return ResponseEntity.ok(response);
    }
}
