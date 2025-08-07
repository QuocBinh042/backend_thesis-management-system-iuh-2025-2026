package vn.fit.iuh.thesis_service.controllers.registration;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import vn.fit.iuh.thesis_service.constants.AppConstants;
import vn.fit.iuh.thesis_service.dtos.request.registration.BulkDecideSupervisorAssignmentByIdsRequest;
import vn.fit.iuh.thesis_service.dtos.request.registration.SupervisorAssignmentCreateRequest;
import vn.fit.iuh.thesis_service.dtos.request.registration.SupervisorAssignmentUpdateRequest;
import vn.fit.iuh.thesis_service.dtos.response.registration.SupervisorAssignmentInfoResponse;
import vn.fit.iuh.thesis_service.dtos.response.registration.SupervisorAssignmentResponse;
import vn.fit.iuh.thesis_service.dtos.response.academic.PaginationResponse;
import vn.fit.iuh.thesis_service.services.registration.SupervisorAssignmentService;

import java.util.List;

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
    public ResponseEntity<SupervisorAssignmentResponse> create(@Valid @RequestBody SupervisorAssignmentCreateRequest request) {
        log.info("Creating new supervisor assignment for student: {}", request.getStudentId());
        return ResponseEntity.ok(supervisorAssignmentService.create(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<SupervisorAssignmentResponse> update(
            @PathVariable("id") String id,
            @Valid @RequestBody SupervisorAssignmentUpdateRequest request) {
        log.info("Updating supervisor assignment with id: {}", id);
        return ResponseEntity.ok(supervisorAssignmentService.update(id, request));
    }

    @PutMapping("/bulk-decision")
    public ResponseEntity<Integer> bulkDecideByIds(
            @RequestBody @Valid BulkDecideSupervisorAssignmentByIdsRequest request
    ) {
        int count = supervisorAssignmentService.bulkDecideByIds(request);
        log.info("Bulk decision completed. Status: {}, Updated count: {}, Actor: {}, Target IDs: {}",
                request.getStatus(), count, request.getActorId(), request.getIds());
        return ResponseEntity.ok(count);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable("id") String id) {
        log.info("Deleting supervisor assignment with id: {}", id);
        supervisorAssignmentService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}")
    public ResponseEntity<SupervisorAssignmentResponse> findById(@PathVariable("id") String id) {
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
    public ResponseEntity<List<SupervisorAssignmentInfoResponse>> findByStudentId(
            @PathVariable("studentId") String studentId) {
        log.info("Finding supervisor assignments for student: {}", studentId);
        return ResponseEntity.ok(supervisorAssignmentService.findByStudentId(studentId));
    }

    @GetMapping("/supervisor/{supervisorId}")
    public ResponseEntity<List<SupervisorAssignmentInfoResponse>> findBySupervisorId(
            @PathVariable("supervisorId") String supervisorId) {
        log.info("Finding supervisor assignments for supervisor: {}", supervisorId);
        return ResponseEntity.ok(supervisorAssignmentService.findBySupervisorId(supervisorId));
    }

    @GetMapping("/student/{studentId}/supervisor/{supervisorId}")
    public ResponseEntity<List<SupervisorAssignmentResponse>> findByStudentIdAndSupervisorId(
            @PathVariable String studentId,
            @PathVariable String supervisorId) {
        log.info("Finding supervisor assignments for student: {} and supervisor: {}", studentId, supervisorId);
        return ResponseEntity.ok(supervisorAssignmentService.findByStudentIdAndSupervisorId(studentId, supervisorId));
    }

    @GetMapping("/registration-period/{id}")
    public ResponseEntity<PaginationResponse<SupervisorAssignmentInfoResponse>> getAssignmentsByPeriod(
            @PathVariable("id") String registrationPeriodId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        return ResponseEntity.ok(
                supervisorAssignmentService.findByRegistrationPeriod(registrationPeriodId, page, size)
        );
    }

    @PutMapping("/{id}/decide-and-update")
    public ResponseEntity<Boolean> decideAndUpdateStatus(
            @PathVariable("id") String assignmentId, @RequestBody SupervisorAssignmentUpdateRequest updateRequest) {
        boolean result = supervisorAssignmentService.decideAndUpdateStatus(assignmentId, updateRequest);
        return ResponseEntity.ok(result);
    }

}
