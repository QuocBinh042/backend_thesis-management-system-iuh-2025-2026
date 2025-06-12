package vn.fit.iuh.thesis_service.controllers;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import vn.fit.iuh.thesis_service.constants.AppConstants;
import vn.fit.iuh.thesis_service.constants.enums.StageKey;
import vn.fit.iuh.thesis_service.dtos.request.SupervisorAssignmentRequest;
import vn.fit.iuh.thesis_service.dtos.response.SupervisorAssignmentResponse;
import vn.fit.iuh.thesis_service.dtos.response.PaginationResponse;
import vn.fit.iuh.thesis_service.services.SupervisorAssignmentService;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file SupervisorAssignmentController.java
 * @date 6/11/2025 3:11 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/supervisor-assignments")
public class SupervisorAssignmentController {
    private final SupervisorAssignmentService supervisorAssignmentService;

    @PostMapping
    public ResponseEntity<SupervisorAssignmentResponse> create(@Valid @RequestBody SupervisorAssignmentRequest request) {
        log.info("Creating new supervisor assignment for student: {}", request.getStudentId());
        return ResponseEntity.ok(supervisorAssignmentService.create(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<SupervisorAssignmentResponse> update(
            @PathVariable String id,
            @Valid @RequestBody SupervisorAssignmentRequest request) {
        log.info("Updating supervisor assignment with id: {}", id);
        return ResponseEntity.ok(supervisorAssignmentService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable String id) {
        log.info("Deleting supervisor assignment with id: {}", id);
        supervisorAssignmentService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}")
    public ResponseEntity<SupervisorAssignmentResponse> findById(@PathVariable String id) {
        log.info("Finding supervisor assignment with id: {}", id);
        return ResponseEntity.ok(supervisorAssignmentService.findById(id));
    }

    @GetMapping
    public ResponseEntity<PaginationResponse<SupervisorAssignmentResponse>> findAll(
            @RequestParam(defaultValue = AppConstants.PAGE_NUMBER) int page,
            @RequestParam(defaultValue = AppConstants.PAGE_SIZE) int pageSize) {
        log.info("Finding all supervisor assignments with page: {}, size: {}", page, pageSize);
        return ResponseEntity.ok(supervisorAssignmentService.findAll(page, pageSize));
    }

    @GetMapping("/student/{studentId}")
    public ResponseEntity<PaginationResponse<SupervisorAssignmentResponse>> findByStudentId(
            @PathVariable String studentId,
            @RequestParam(defaultValue = AppConstants.PAGE_NUMBER) int page,
            @RequestParam(defaultValue = AppConstants.PAGE_SIZE) int pageSize) {
        log.info("Finding supervisor assignments for student: {}", studentId);
        return ResponseEntity.ok(supervisorAssignmentService.findByStudentId(studentId, page, pageSize));
    }

    @GetMapping("/supervisor/{supervisorId}")
    public ResponseEntity<PaginationResponse<SupervisorAssignmentResponse>> findBySupervisorId(
            @PathVariable String supervisorId,
            @RequestParam(defaultValue = AppConstants.PAGE_NUMBER) int page,
            @RequestParam(defaultValue = AppConstants.PAGE_SIZE) int pageSize) {
        log.info("Finding supervisor assignments for supervisor: {}", supervisorId);
        return ResponseEntity.ok(supervisorAssignmentService.findBySupervisorId(supervisorId, page, pageSize));
    }

    @GetMapping("/milestone/{stageKey}")
    public ResponseEntity<PaginationResponse<SupervisorAssignmentResponse>> findByMilestoneStageKey(
            @PathVariable StageKey stageKey,
            @RequestParam(defaultValue = AppConstants.PAGE_NUMBER) int page,
            @RequestParam(defaultValue = AppConstants.PAGE_SIZE) int pageSize) {
        log.info("Finding supervisor assignments for milestone stage: {}", stageKey);
        return ResponseEntity.ok(supervisorAssignmentService.findByMilestoneStageKey(stageKey, page, pageSize));
    }

    @GetMapping("/student/{studentId}/supervisor/{supervisorId}")
    public ResponseEntity<PaginationResponse<SupervisorAssignmentResponse>> findByStudentIdAndSupervisorId(
            @PathVariable String studentId,
            @PathVariable String supervisorId,
            @RequestParam(defaultValue = AppConstants.PAGE_NUMBER) int page,
            @RequestParam(defaultValue = AppConstants.PAGE_SIZE) int pageSize) {
        log.info("Finding supervisor assignments for student: {} and supervisor: {}", studentId, supervisorId);
        return ResponseEntity.ok(supervisorAssignmentService.findByStudentIdAndSupervisorId(studentId, supervisorId, page, pageSize));
    }
}
