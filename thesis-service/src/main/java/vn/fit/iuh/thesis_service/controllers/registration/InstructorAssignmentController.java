package vn.fit.iuh.thesis_service.controllers.registration;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import vn.fit.iuh.thesis_service.constants.AppConstants;
import vn.fit.iuh.thesis_service.dtos.request.registration.*;
import vn.fit.iuh.thesis_service.dtos.response.registration.*;
import vn.fit.iuh.thesis_service.dtos.response.common.PaginationResponse;
import vn.fit.iuh.thesis_service.services.registration.InstructorAssignmentService;

import java.util.List;

/**
 * REST Controller for managing instructor assignments.
 *
 * @author IUH Software Development Team
 * @version 1.0
 * @file InstructorAssignmentController.java
 * @date 6/11/2025 3:11 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/instructor-assignments")
public class InstructorAssignmentController {
    private final InstructorAssignmentService instructorAssignmentService;

    @PostMapping
    public ResponseEntity<InstructorAssignmentResponse> create(@Valid @RequestBody InstructorAssignmentCreateRequest request) {
        return ResponseEntity.ok(instructorAssignmentService.create(request));
    }

    @GetMapping("/{id}")
    public ResponseEntity<InstructorAssignmentResponse> findById(@PathVariable("id") String id) {
        return ResponseEntity.ok(instructorAssignmentService.findById(id));
    }

    @GetMapping
    public ResponseEntity<PaginationResponse<InstructorAssignmentResponse>> findAll(
            @RequestParam(name = "page", defaultValue = AppConstants.PAGE_NUMBER) int page,
            @RequestParam(name = "pageSize", defaultValue = AppConstants.PAGE_SIZE) int pageSize) {
        return ResponseEntity.ok(instructorAssignmentService.findAll(page, pageSize));
    }

    @PutMapping("/{id}")
    public ResponseEntity<InstructorAssignmentResponse> update(
            @PathVariable("id") String id,
            @Valid @RequestBody InstructorAssignmentUpdateRequest request) {
        return ResponseEntity.ok(instructorAssignmentService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable("id") String id) {
        instructorAssignmentService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/students/{studentId}")
    public ResponseEntity<List<InstructorAssignmentInfoResponse>> findByStudentId(
            @PathVariable("studentId") String studentId) {
        return ResponseEntity.ok(instructorAssignmentService.findByStudentId(studentId));
    }

    @GetMapping("/students/{studentId}/instructors/{instructorId}")
    public ResponseEntity<List<InstructorAssignmentResponse>> findByStudentIdAndInstructorId(
            @PathVariable("studentId") String studentId,
            @PathVariable("instructorId") String instructorId) {
        log.info("[CONTROLLER] findByStudentIdAndInstructorId called with studentId={}, instructorId={}", studentId, instructorId);
        return ResponseEntity.ok(instructorAssignmentService.findByStudentIdAndInstructorId(studentId, instructorId));
    }

    @GetMapping("/instructors/{instructorId}")
    public ResponseEntity<List<InstructorAssignmentInfoResponse>> findByInstructorId(
            @PathVariable("instructorId") String instructorId) {
        return ResponseEntity.ok(instructorAssignmentService.findByInstructorId(instructorId));
    }

    @PutMapping("/bulk-decision")
    public ResponseEntity<Integer> bulkDecideByIds(
            @RequestBody @Valid BulkDecideInstructorAssignmentByIdsRequest request
    ) {
        int updatedCount = instructorAssignmentService.bulkDecideByIds(request);
        return ResponseEntity.ok(updatedCount);
    }

    @PutMapping("/{id}/decide")
    public ResponseEntity<Boolean> decideAndUpdateStatus(
            @PathVariable("id") String assignmentId, 
            @RequestBody InstructorAssignmentUpdateRequest updateRequest) {
        boolean result = instructorAssignmentService.decideAndUpdateStatus(assignmentId, updateRequest);
        return ResponseEntity.ok(result);
    }

    @PostMapping("/bulk")
    public ResponseEntity<BulkAssignmentResultResponse> bulkCreateAndApprove(
            @Valid @RequestBody BulkInstructorAssignmentRequest request) {
        log.info("[BULK-CREATE-AND-APPROVE-CONTROLLER] Received bulk assignment request, totalStudents={}", 
                request.getAssignments().size());
        BulkAssignmentResultResponse response = instructorAssignmentService.bulkCreateAndApprove(request);
        log.info("[BULK-CREATE-AND-APPROVE-CONTROLLER] Completed, successCount={}, failedCount={}", 
                response.getSuccessCount(), response.getFailedCount());
        return ResponseEntity.ok(response);
    }

}
