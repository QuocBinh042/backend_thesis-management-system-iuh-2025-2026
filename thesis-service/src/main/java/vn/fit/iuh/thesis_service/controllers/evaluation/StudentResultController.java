package vn.fit.iuh.thesis_service.controllers.evaluation;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import vn.fit.iuh.thesis_service.constants.AppConstants;
import vn.fit.iuh.thesis_service.dtos.request.evaluation.StudentResultCreateRequest;
import vn.fit.iuh.thesis_service.dtos.request.evaluation.StudentResultUpdateRequest;
import vn.fit.iuh.thesis_service.dtos.response.evaluation.StudentResultResponse;
import vn.fit.iuh.thesis_service.dtos.response.common.PaginationResponse;
import vn.fit.iuh.thesis_service.services.evaluation.StudentResultService;

import java.util.List;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file StudentResultController.java
 * @date 8/12/2025 10:25 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/student-results")
public class StudentResultController {

    private final StudentResultService studentResultService;

    @PostMapping
    public ResponseEntity<StudentResultResponse> create(@Valid @RequestBody StudentResultCreateRequest request) {
        log.info("Creating new student result for student: {}", request.getStudentId());
        return ResponseEntity.ok(studentResultService.create(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<StudentResultResponse> update(
            @PathVariable("id") String id,
            @Valid @RequestBody StudentResultUpdateRequest request) {
        log.info("Updating student result with id: {}", id);
        return ResponseEntity.ok(studentResultService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable("id") String id) {
        log.info("Deleting student result with id: {}", id);
        studentResultService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}")
    public ResponseEntity<StudentResultResponse> findById(@PathVariable("id") String id) {
        log.info("Finding student result with id: {}", id);
        return ResponseEntity.ok(studentResultService.findById(id));
    }

    @GetMapping("/student/{studentId}")
    public ResponseEntity<StudentResultResponse> findByStudentId(@PathVariable String studentId) {
        log.info("Finding student result for student: {}", studentId);
        return ResponseEntity.ok(studentResultService.findByStudentId(studentId));
    }

    @GetMapping
    public ResponseEntity<PaginationResponse<StudentResultResponse>> findAll(
            @RequestParam(name = "page", defaultValue = AppConstants.PAGE_NUMBER) int page,
            @RequestParam(name = "pageSize", defaultValue = AppConstants.PAGE_SIZE) int pageSize) {
        log.info("Finding all student results with page: {}, size: {}", page, pageSize);
        return ResponseEntity.ok(studentResultService.findAll(page, pageSize));
    }

    @GetMapping("/final-result/{result}")
    public ResponseEntity<List<StudentResultResponse>> findByFinalResult(@PathVariable String result) {
        log.info("Finding student results by final result: {}", result);
        return ResponseEntity.ok(studentResultService.findByFinalResult(result));
    }

    @GetMapping("/score-range")
    public ResponseEntity<List<StudentResultResponse>> findByScoreRange(
            @RequestParam(name = "minScore") Double minScore,
            @RequestParam(name = "maxScore") Double maxScore) {
        log.info("Finding student results by score range: {} - {}", minScore, maxScore);
        return ResponseEntity.ok(studentResultService.findByScoreRange(minScore, maxScore));
    }
}
