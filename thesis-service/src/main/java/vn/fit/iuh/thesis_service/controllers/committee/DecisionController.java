package vn.fit.iuh.thesis_service.controllers.committee;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import vn.fit.iuh.thesis_service.constants.AppConstants;
import vn.fit.iuh.thesis_service.dtos.request.committee.DecisionRequest;
import vn.fit.iuh.thesis_service.dtos.response.common.PaginationResponse;
import vn.fit.iuh.thesis_service.dtos.response.committee.DecisionResponse;
import vn.fit.iuh.thesis_service.services.committee.DecisionService;

import java.util.List;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file DecisionController.java
 * @date 8/1/2025 7:30 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@RestController
@RequestMapping("/decisions")
@RequiredArgsConstructor
public class DecisionController {
    private final DecisionService decisionService;

    @PostMapping
    public ResponseEntity<DecisionResponse> create(@Valid @RequestBody DecisionRequest request) {
        return ResponseEntity.ok(decisionService.create(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<DecisionResponse> update(
            @PathVariable String id,
            @Valid @RequestBody DecisionRequest request) {
        return ResponseEntity.ok(decisionService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable String id) {
        decisionService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}")
    public ResponseEntity<DecisionResponse> findById(@PathVariable String id) {
        return ResponseEntity.ok(decisionService.findById(id));
    }

    @GetMapping
    public ResponseEntity<PaginationResponse<DecisionResponse>> findAll(
            @RequestParam(name = "page", defaultValue = AppConstants.PAGE_NUMBER) int page,
            @RequestParam(name = "pageSize", defaultValue = AppConstants.PAGE_SIZE) int pageSize) {
        return ResponseEntity.ok(decisionService.findAll(page, pageSize));
    }

    @GetMapping("/period/{periodId}")
    public ResponseEntity<List<DecisionResponse>> findByPeriodId(@PathVariable String periodId) {
        return ResponseEntity.ok(decisionService.findByPeriodId(periodId));
    }
}
