package vn.fit.iuh.thesis_service.controllers;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import vn.fit.iuh.thesis_service.constants.enums.StageKey;
import vn.fit.iuh.thesis_service.dtos.request.SupervisorAssignmentRequest;
import vn.fit.iuh.thesis_service.dtos.response.SupervisorAssignmentResponse;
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
@RequestMapping("/api/v1/supervisor-assignments")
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
    public ResponseEntity<Page<SupervisorAssignmentResponse>> findAll(Pageable pageable) {
        log.info("Finding all supervisor assignments with page: {}, size: {}", pageable.getPageNumber(), pageable.getPageSize());
        return ResponseEntity.ok(supervisorAssignmentService.findAll(pageable));
    }

    @GetMapping("/student/{studentId}")
    public ResponseEntity<Page<SupervisorAssignmentResponse>> findByStudentId(
            @PathVariable String studentId,
            Pageable pageable) {
        log.info("Finding supervisor assignments for student: {}", studentId);
        return ResponseEntity.ok(supervisorAssignmentService.findByStudentId(studentId, pageable));
    }

    @GetMapping("/supervisor/{supervisorId}")
    public ResponseEntity<Page<SupervisorAssignmentResponse>> findBySupervisorId(
            @PathVariable String supervisorId,
            Pageable pageable) {
        log.info("Finding supervisor assignments for supervisor: {}", supervisorId);
        return ResponseEntity.ok(supervisorAssignmentService.findBySupervisorId(supervisorId, pageable));
    }

    @GetMapping("/milestone/{stageKey}")
    public ResponseEntity<Page<SupervisorAssignmentResponse>> findByMilestoneStageKey(
            @PathVariable StageKey stageKey,
            Pageable pageable) {
        log.info("Finding supervisor assignments for milestone stage: {}", stageKey);
        return ResponseEntity.ok(supervisorAssignmentService.findByMilestoneStageKey(stageKey, pageable));
    }

    @GetMapping("/student/{studentId}/supervisor/{supervisorId}")
    public ResponseEntity<Page<SupervisorAssignmentResponse>> findByStudentIdAndSupervisorId(
            @PathVariable String studentId,
            @PathVariable String supervisorId,
            Pageable pageable) {
        log.info("Finding supervisor assignments for student: {} and supervisor: {}", studentId, supervisorId);
        return ResponseEntity.ok(supervisorAssignmentService.findByStudentIdAndSupervisorId(studentId, supervisorId, pageable));
    }
}
