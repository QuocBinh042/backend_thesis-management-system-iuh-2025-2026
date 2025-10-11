package vn.fit.iuh.thesis_service.controllers.committee;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import vn.fit.iuh.thesis_service.constants.AppConstants;
import vn.fit.iuh.thesis_service.dtos.request.committee.CommitteeSessionCreateRequest;
import vn.fit.iuh.thesis_service.dtos.request.committee.CommitteeSessionUpdateRequest;
import vn.fit.iuh.thesis_service.dtos.response.committee.CommitteeSessionResponse;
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
@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/committee-sessions")
public class CommitteeSessionController {

    private final CommitteeSessionService committeeSessionService;

    @PostMapping
    public ResponseEntity<CommitteeSessionResponse> create(@Valid @RequestBody CommitteeSessionCreateRequest request) {
        log.info("Creating new committee session for student: {}", request.getStudentId());
        return ResponseEntity.ok(committeeSessionService.create(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<CommitteeSessionResponse> update(
            @PathVariable("id") String id,
            @Valid @RequestBody CommitteeSessionUpdateRequest request) {
        log.info("Updating committee session with id: {}", id);
        return ResponseEntity.ok(committeeSessionService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable("id") String id) {
        log.info("Deleting committee session with id: {}", id);
        committeeSessionService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}")
    public ResponseEntity<CommitteeSessionResponse> findById(@PathVariable("id") String id) {
        log.info("Finding committee session with id: {}", id);
        return ResponseEntity.ok(committeeSessionService.findById(id));
    }

    @GetMapping
    public ResponseEntity<PaginationResponse<CommitteeSessionResponse>> findAll(
            @RequestParam(defaultValue = AppConstants.PAGE_NUMBER) int page,
            @RequestParam(defaultValue = AppConstants.PAGE_SIZE) int pageSize) {
        log.info("Finding all committee sessions with page: {}, size: {}", page, pageSize);
        return ResponseEntity.ok(committeeSessionService.findAll(page, pageSize));
    }

    @GetMapping("/student/{studentId}")
    public ResponseEntity<List<CommitteeSessionResponse>> findByStudentId(
            @PathVariable String studentId) {
        log.info("Finding committee sessions for student: {}", studentId);
        return ResponseEntity.ok(committeeSessionService.findByStudentId(studentId));
    }

    @GetMapping("/student/{studentId}/paginated")
    public ResponseEntity<PaginationResponse<CommitteeSessionResponse>> findByStudentIdPaginated(
            @PathVariable String studentId,
            @RequestParam(defaultValue = AppConstants.PAGE_NUMBER) int page,
            @RequestParam(defaultValue = AppConstants.PAGE_SIZE) int pageSize) {
        log.info("Finding committee sessions for student: {} with page: {}, size: {}",
                studentId, page, pageSize);
        return ResponseEntity.ok(committeeSessionService.findByStudentId(studentId, page, pageSize));
    }

    @PutMapping("/committee/{committeeId}/student/{studentId}/role-assignments")
    public ResponseEntity<CommitteeSessionResponse> updateRoleAssignments(
            @PathVariable String committeeId,
            @PathVariable String studentId,
            @Valid @RequestBody List<RoleAssignment> roleAssignments) {
        log.info("Updating role assignments for student: {} in committee: {}", studentId, committeeId);
        return ResponseEntity.ok(committeeSessionService.updateRoleAssignments(committeeId, studentId, roleAssignments));
    }
}
