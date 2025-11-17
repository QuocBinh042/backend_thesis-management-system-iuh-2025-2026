package vn.fit.iuh.thesis_service.controllers.committee;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import vn.fit.iuh.thesis_service.constants.AppConstants;
import vn.fit.iuh.thesis_service.dtos.request.committee.CommitteeSessionCreateRequest;
import vn.fit.iuh.thesis_service.dtos.request.committee.CommitteeSessionUpdateRequest;
import vn.fit.iuh.thesis_service.dtos.request.committee.BulkUpdateSessionResultRequest;
import vn.fit.iuh.thesis_service.dtos.request.committee.BulkUpdateMemberScoresRequest;
import vn.fit.iuh.thesis_service.dtos.response.committee.CommitteeSessionResponse;
import vn.fit.iuh.thesis_service.dtos.response.committee.BulkUpdateSessionResultResponse;
import vn.fit.iuh.thesis_service.dtos.response.common.PaginationResponse;
import vn.fit.iuh.thesis_service.domain.committee.RoleAssignment;
import vn.fit.iuh.thesis_service.services.committee.CommitteeSessionService;

import java.util.List;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file CommitteeSessionController.java
 * @date 8/12/2025 9:56 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/committee-sessions")
public class CommitteeSessionController {

    private final CommitteeSessionService committeeSessionService;

    @PostMapping
    public ResponseEntity<CommitteeSessionResponse> create(@Valid @RequestBody CommitteeSessionCreateRequest request) {
        return ResponseEntity.ok(committeeSessionService.create(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<CommitteeSessionResponse> update(
            @PathVariable("id") String id,
            @Valid @RequestBody CommitteeSessionUpdateRequest request) {
        return ResponseEntity.ok(committeeSessionService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable("id") String id) {
        committeeSessionService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}")
    public ResponseEntity<CommitteeSessionResponse> findById(@PathVariable("id") String id) {
        return ResponseEntity.ok(committeeSessionService.findById(id));
    }

    @GetMapping
    public ResponseEntity<PaginationResponse<CommitteeSessionResponse>> findAll(
            @RequestParam(name = "page", defaultValue = AppConstants.PAGE_NUMBER) int page,
            @RequestParam(name = "pageSize", defaultValue = AppConstants.PAGE_SIZE) int pageSize) {
        return ResponseEntity.ok(committeeSessionService.findAll(page, pageSize));
    }

    @GetMapping("/student/{studentId}")
    public ResponseEntity<List<CommitteeSessionResponse>> findByStudentId(
            @PathVariable String studentId) {
        return ResponseEntity.ok(committeeSessionService.findByStudentId(studentId));
    }

    @GetMapping("/student/{studentId}/paginated")
    public ResponseEntity<PaginationResponse<CommitteeSessionResponse>> findByStudentIdPaginated(
            @PathVariable String studentId,
            @RequestParam(name = "page", defaultValue = AppConstants.PAGE_NUMBER) int page,
            @RequestParam(name = "pageSize", defaultValue = AppConstants.PAGE_SIZE) int pageSize) {
        return ResponseEntity.ok(committeeSessionService.findByStudentId(studentId, page, pageSize));
    }

    @PutMapping("/committee/{committeeId}/student/{studentId}/role-assignments")
    public ResponseEntity<CommitteeSessionResponse> updateRoleAssignments(
            @PathVariable String committeeId,
            @PathVariable String studentId,
            @Valid @RequestBody List<RoleAssignment> roleAssignments) {
        return ResponseEntity.ok(committeeSessionService.updateRoleAssignments(committeeId, studentId, roleAssignments));
    }

    @GetMapping("/committee/{committeeId}/student/{studentId}/exists")
    public ResponseEntity<Boolean> existsByCommitteeAndStudent(
            @PathVariable String committeeId,
            @PathVariable String studentId) {
        return ResponseEntity.ok(committeeSessionService.existsByCommitteeAndStudent(committeeId, studentId));
    }

    @GetMapping("/committee/{committeeId}/student/{studentId}")
    public ResponseEntity<CommitteeSessionResponse> findByCommitteeAndStudent(
            @PathVariable String committeeId,
            @PathVariable String studentId) {
        return ResponseEntity.ok(committeeSessionService.findByCommitteeAndStudent(committeeId, studentId));
    }

    @GetMapping("/committee/{committeeId}")
    public ResponseEntity<List<CommitteeSessionResponse>> findByCommitteeId(
            @PathVariable String committeeId) {
        return ResponseEntity.ok(committeeSessionService.findByCommitteeId(committeeId));
    }

    @PutMapping("/bulk-update-results")
    public ResponseEntity<BulkUpdateSessionResultResponse> bulkUpdateSessionResult(
            @Valid @RequestBody BulkUpdateSessionResultRequest request) {
        return ResponseEntity.ok(committeeSessionService.bulkUpdateSessionResult(request));
    }

    @PutMapping("/committee/{committeeId}/member-scores")
    public ResponseEntity<BulkUpdateSessionResultResponse> bulkUpdateMemberScores(
        @PathVariable String committeeId,
        @Valid @RequestBody BulkUpdateMemberScoresRequest request
    ) {
        return ResponseEntity.ok(
            committeeSessionService.bulkUpdateMemberScores(committeeId, request.getStudentScores())
        );
    }
}
