package vn.fit.iuh.thesis_service.controllers.academic;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import vn.fit.iuh.thesis_service.constants.AppConstants;
import vn.fit.iuh.thesis_service.constants.enums.AdjustmentStatus;
import vn.fit.iuh.thesis_service.constants.enums.AdjustmentType;
import vn.fit.iuh.thesis_service.dtos.request.academic.AdjustmentRequestDecisionRequest;
import vn.fit.iuh.thesis_service.dtos.request.academic.AdjustmentRequestSubmitRequest;
import vn.fit.iuh.thesis_service.dtos.response.academic.AdjustmentRequestResponse;
import vn.fit.iuh.thesis_service.dtos.response.common.PaginationResponse;
import vn.fit.iuh.thesis_service.services.academic.AdjustmentRequestService;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file AdjustmentRequestController.java
 * @date 12/3/2025 5:00 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@RestController
@RequestMapping("/adjustment-requests")
@RequiredArgsConstructor
public class AdjustmentRequestController {

    private final AdjustmentRequestService adjustmentRequestService;

    @GetMapping
    public ResponseEntity<PaginationResponse<AdjustmentRequestResponse>> getRequests(
            @RequestParam(required = false) AdjustmentStatus status,
            @RequestParam(required = false) AdjustmentType type,
            @RequestParam(required = false) String cohortId,
            @RequestParam(required = false) String majorId,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String studentId,
            @RequestParam(defaultValue = AppConstants.PAGE_NUMBER) int page,
            @RequestParam(defaultValue = AppConstants.PAGE_SIZE) int pageSize) {
        return ResponseEntity.ok(adjustmentRequestService.getRequests(
                status, type, cohortId, majorId, keyword, studentId, page, pageSize));
    }

    @PostMapping("/submit")
    public ResponseEntity<AdjustmentRequestResponse> submit(@RequestBody AdjustmentRequestSubmitRequest request) {
        return ResponseEntity.ok(adjustmentRequestService.submit(request));
    }

    @PutMapping("/{id}/decide")
    public ResponseEntity<AdjustmentRequestResponse> decide(
            @PathVariable String id,
            @RequestBody AdjustmentRequestDecisionRequest request) {
        return ResponseEntity.ok(adjustmentRequestService.decide(id, request));
    }

    @GetMapping("/all")
    public ResponseEntity<PaginationResponse<AdjustmentRequestResponse>> getAll(
            @RequestParam(required = false) String studentId,
            @RequestParam(required = false) AdjustmentStatus status,
            @RequestParam(required = false) AdjustmentType type,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = AppConstants.PAGE_NUMBER) int page,
            @RequestParam(defaultValue = AppConstants.PAGE_SIZE) int pageSize) {
        return ResponseEntity.ok(adjustmentRequestService.getAll(
                studentId, status, type, keyword, page, pageSize));
    }
}

