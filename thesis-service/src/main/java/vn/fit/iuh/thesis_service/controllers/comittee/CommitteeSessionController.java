package vn.fit.iuh.thesis_service.controllers.comittee;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import vn.fit.iuh.thesis_service.constants.AppConstants;
import vn.fit.iuh.thesis_service.dtos.request.committee.CommitteeSessionCreateRequest;
import vn.fit.iuh.thesis_service.dtos.request.committee.CommitteeSessionUpdateRequest;
import vn.fit.iuh.thesis_service.dtos.response.committee.CommitteeSessionResponse;
import vn.fit.iuh.thesis_service.dtos.response.academic.PaginationResponse;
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
        log.info("Creating new committee session for committee: {}", request.getCommitteeId());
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

    @GetMapping("/committee/{committeeId}")
    public ResponseEntity<List<CommitteeSessionResponse>> findByCommitteeId(
            @PathVariable String committeeId) {
        log.info("Finding committee sessions for committee: {}", committeeId);
        return ResponseEntity.ok(committeeSessionService.findByCommitteeId(committeeId));
    }

    @GetMapping("/committee/{committeeId}/paginated")
    public ResponseEntity<PaginationResponse<CommitteeSessionResponse>> findByCommitteeIdPaginated(
            @PathVariable String committeeId,
            @RequestParam(defaultValue = AppConstants.PAGE_NUMBER) int page,
            @RequestParam(defaultValue = AppConstants.PAGE_SIZE) int pageSize) {
        log.info("Finding committee sessions for committee: {} with page: {}, size: {}",
                committeeId, page, pageSize);
        return ResponseEntity.ok(committeeSessionService.findByCommitteeId(committeeId, page, pageSize));
    }
}
