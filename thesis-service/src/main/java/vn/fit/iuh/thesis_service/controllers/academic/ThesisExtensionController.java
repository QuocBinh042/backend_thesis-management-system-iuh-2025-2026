package vn.fit.iuh.thesis_service.controllers.academic;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import vn.fit.iuh.thesis_service.constants.AppConstants;
import vn.fit.iuh.thesis_service.constants.enums.ExtensionStatus;
import vn.fit.iuh.thesis_service.constants.enums.StageKey;
import vn.fit.iuh.thesis_service.dtos.request.academic.ThesisExtensionDecisionRequest;
import vn.fit.iuh.thesis_service.dtos.request.academic.ThesisExtensionSubmitRequest;
import vn.fit.iuh.thesis_service.dtos.response.academic.ThesisExtensionResponse;
import vn.fit.iuh.thesis_service.dtos.response.common.PaginationResponse;
import vn.fit.iuh.thesis_service.services.academic.ThesisExtensionService;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file ThesisExtensionController.java
 * @date 11/10/2025 11:17 AM
 * @project Thesis Management System
 * Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@RestController
@RequestMapping("/thesis-extensions")
@RequiredArgsConstructor
public class ThesisExtensionController {

    private final ThesisExtensionService thesisExtensionService;

    @GetMapping("/students")
    public ResponseEntity<PaginationResponse<ThesisExtensionResponse>> getStudentExtensions(
            @RequestParam(name = "status", required = false) ExtensionStatus status,
            @RequestParam(name = "type", required = false) StageKey type,
            @RequestParam(name = "cohortId", required = false) String cohortId,
            @RequestParam(name = "majorId", required = false) String majorId,
            @RequestParam(name = "keyword", required = false) String keyword,
            @RequestParam(name = "studentId", required = false) String studentId,
            @RequestParam(name = "page", defaultValue = AppConstants.PAGE_NUMBER) int page,
            @RequestParam(name = "pageSize", defaultValue = AppConstants.PAGE_SIZE) int pageSize) {
        PaginationResponse<ThesisExtensionResponse> response = thesisExtensionService.getExtensions(
                status,
                type,
                cohortId,
                majorId,
                keyword,
                studentId,
                page,
                pageSize);
        return ResponseEntity.ok(response);
    }

    @PostMapping
    public ResponseEntity<ThesisExtensionResponse> submitExtension(
            @RequestBody ThesisExtensionSubmitRequest request) {
        ThesisExtensionResponse response = thesisExtensionService.submit(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/{extensionId}/decision")
    public ResponseEntity<ThesisExtensionResponse> decideExtension(
            @PathVariable("extensionId") String extensionId,
            @RequestBody ThesisExtensionDecisionRequest request) {
        ThesisExtensionResponse response = thesisExtensionService.decide(extensionId, request);
        return ResponseEntity.ok(response);
    }
}

