package vn.fit.iuh.thesis_service.controllers.evaluation;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import vn.fit.iuh.thesis_service.constants.AppConstants;
import vn.fit.iuh.thesis_service.constants.enums.DegreeLevel;
import vn.fit.iuh.thesis_service.constants.enums.MasterTrack;
import vn.fit.iuh.thesis_service.dtos.request.evaluation.EvaluationCriteriaRequest;
import vn.fit.iuh.thesis_service.dtos.request.evaluation.EvaluationCriteriaSearchRequest;
import vn.fit.iuh.thesis_service.dtos.response.academic.PaginationResponse;
import vn.fit.iuh.thesis_service.dtos.response.evaluation.EvaluationCriteriaResponse;
import vn.fit.iuh.thesis_service.services.evaluation.EvaluationCriteriaService;

import java.util.List;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file EvaluationCriteriaController.java
 * @date 8/31/2025 6:47 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/evaluation-criteria")
public class EvaluationCriteriaController {
    
    private final EvaluationCriteriaService evaluationCriteriaService;

    @PostMapping
    public ResponseEntity<EvaluationCriteriaResponse> create(@Valid @RequestBody EvaluationCriteriaRequest request) {
        log.info("Creating new evaluation criteria: {}", request.getName());
        return ResponseEntity.ok(evaluationCriteriaService.create(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<EvaluationCriteriaResponse> update(
            @PathVariable("id") String id,
            @Valid @RequestBody EvaluationCriteriaRequest request) {
        log.info("Updating evaluation criteria with id: {}", id);
        return ResponseEntity.ok(evaluationCriteriaService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable("id") String id) {
        log.info("Deleting evaluation criteria with id: {}", id);
        evaluationCriteriaService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}")
    public ResponseEntity<EvaluationCriteriaResponse> findById(@PathVariable("id") String id) {
        log.info("Finding evaluation criteria with id: {}", id);
        return ResponseEntity.ok(evaluationCriteriaService.findById(id));
    }

    @GetMapping
    public ResponseEntity<PaginationResponse<EvaluationCriteriaResponse>> findAll(
            @RequestParam(defaultValue = AppConstants.PAGE_NUMBER) int page,
            @RequestParam(defaultValue = AppConstants.PAGE_SIZE) int pageSize) {
        log.info("Finding all evaluation criteria with page: {}, size: {}", page, pageSize);
        return ResponseEntity.ok(evaluationCriteriaService.findAll(page, pageSize));
    }

    @PostMapping("/search")
    public ResponseEntity<List<EvaluationCriteriaResponse>> search(@RequestBody EvaluationCriteriaSearchRequest searchRequest) {
        log.info("Searching evaluation criteria with filters: degreeLevel={}, track={}, type={}, majorId={}, active={}",
                searchRequest.getDegreeLevel(), searchRequest.getTrack(), searchRequest.getType(), 
                searchRequest.getMajorId(), searchRequest.getActive());
        return ResponseEntity.ok(evaluationCriteriaService.search(searchRequest));
    }

}
