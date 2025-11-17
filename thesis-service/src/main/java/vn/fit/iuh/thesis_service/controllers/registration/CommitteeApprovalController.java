package vn.fit.iuh.thesis_service.controllers.registration;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import vn.fit.iuh.thesis_service.constants.AppConstants;
import vn.fit.iuh.thesis_service.dtos.request.registration.CommitteeApprovalCreateRequest;
import vn.fit.iuh.thesis_service.dtos.response.common.PaginationResponse;
import vn.fit.iuh.thesis_service.dtos.response.registration.CommitteeApprovalResponse;
import vn.fit.iuh.thesis_service.services.registration.CommitteeApprovalService;

import java.util.List;

/**
 * REST Controller for managing committee approvals.
 *
 * @author IUH Software Development Team
 * @version 1.0
 * @file CommitteeApprovalController.java
 * @date 10/24/2025 12:00 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/committee-approvals")
public class CommitteeApprovalController {
    
    private final CommitteeApprovalService committeeApprovalService;

    @PostMapping
    public ResponseEntity<CommitteeApprovalResponse> create(
            @Valid @RequestBody CommitteeApprovalCreateRequest request) {
        return ResponseEntity.ok(committeeApprovalService.create(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<CommitteeApprovalResponse> update(
            @PathVariable String id,
            @Valid @RequestBody CommitteeApprovalCreateRequest request) {
        return ResponseEntity.ok(committeeApprovalService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable String id) {
        committeeApprovalService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}")
    public ResponseEntity<CommitteeApprovalResponse> findById(@PathVariable String id) {
        return ResponseEntity.ok(committeeApprovalService.findById(id));
    }

    @GetMapping
    public ResponseEntity<PaginationResponse<CommitteeApprovalResponse>> findAll(
            @RequestParam(name = "page", defaultValue = AppConstants.PAGE_NUMBER) int page,
            @RequestParam(name = "pageSize", defaultValue = AppConstants.PAGE_SIZE) int pageSize) {
        return ResponseEntity.ok(committeeApprovalService.findAll(page, pageSize));
    }

    @GetMapping("/student/{studentId}")
    public ResponseEntity<List<CommitteeApprovalResponse>> findByStudentId(
            @PathVariable String studentId) {
        return ResponseEntity.ok(committeeApprovalService.findByStudentId(studentId));
    }

    @GetMapping("/period/{periodId}")
    public ResponseEntity<List<CommitteeApprovalResponse>> findByPeriodId(
            @PathVariable String periodId) {
        return ResponseEntity.ok(committeeApprovalService.findByPeriodId(periodId));
    }
}

