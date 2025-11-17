package vn.fit.iuh.thesis_service.controllers.registration;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import vn.fit.iuh.thesis_service.constants.AppConstants;
import vn.fit.iuh.thesis_service.dtos.request.registration.StudentRegistrationCreateRequest;
import vn.fit.iuh.thesis_service.dtos.response.common.PaginationResponse;
import vn.fit.iuh.thesis_service.dtos.response.registration.StudentRegistrationInstructorDetailResponse;
import vn.fit.iuh.thesis_service.dtos.response.registration.StudentRegistrationResponse;
import vn.fit.iuh.thesis_service.dtos.response.registration.StudentTimelineOverviewResponse;
import vn.fit.iuh.thesis_service.dtos.response.registration.StudentWithAssignmentsResponse;
import vn.fit.iuh.thesis_service.services.registration.StudentRegistrationService;

import java.util.List;

/**
 * REST Controller for managing student registrations.
 *
 * @author IUH Software Development Team
 * @version 1.0
 * @file StudentRegistrationController.java
 * @date 8/4/2025 10:55 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/student-registrations")
public class StudentRegistrationController {
    private final StudentRegistrationService studentRegistrationService;

    @PostMapping
    public ResponseEntity<StudentRegistrationResponse> create(@RequestBody StudentRegistrationCreateRequest request) {
        return ResponseEntity.ok(studentRegistrationService.create(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<StudentRegistrationResponse> update(@PathVariable String id,
                                                              @RequestBody StudentRegistrationCreateRequest request) {
        return ResponseEntity.ok(studentRegistrationService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable String id) {
        studentRegistrationService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}")
    public ResponseEntity<StudentRegistrationResponse> findById(@PathVariable String id) {
        return ResponseEntity.ok(studentRegistrationService.findById(id));
    }

    @GetMapping
    public ResponseEntity<PaginationResponse<StudentRegistrationResponse>> findAll(
            @RequestParam(name = "page", defaultValue = AppConstants.PAGE_NUMBER) int page,
            @RequestParam(name = "pageSize", defaultValue = AppConstants.PAGE_SIZE) int pageSize) {
        return ResponseEntity.ok(studentRegistrationService.findAll(page, pageSize));
    }

    @GetMapping("/period/{periodId}")
    public ResponseEntity<PaginationResponse<StudentRegistrationInstructorDetailResponse>> getStudentRegistrationByPeriod(
            @PathVariable String periodId,
            @RequestParam(name = "page", defaultValue = AppConstants.PAGE_NUMBER) int page,
            @RequestParam(name = "pageSize", defaultValue = AppConstants.PAGE_SIZE) int pageSize) {
        return ResponseEntity.ok(studentRegistrationService.getStudentRegistrationByPeriod(
                periodId, page, pageSize));
    }

    @GetMapping("/student/{studentId}")
    public ResponseEntity<List<StudentRegistrationResponse>> findByStudentId(
            @PathVariable("studentId") String studentId) {
        return ResponseEntity.ok(studentRegistrationService.findByStudentId(studentId));
    }


    @GetMapping("/student/{studentId}/details")
    public ResponseEntity<StudentRegistrationInstructorDetailResponse> getStudentDetail(
            @PathVariable String studentId) {
        return studentRegistrationService.getStudentDetail(studentId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.noContent().build());
    }

    @GetMapping("/student/{studentId}/details-full")
    public ResponseEntity<StudentRegistrationInstructorDetailResponse> getStudentDetailWithFullHistory(
            @PathVariable String studentId) {
        return studentRegistrationService.getStudentDetailWithFullHistory(studentId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.noContent().build());
    }

    @GetMapping("/student/{studentId}/timeline")
    public ResponseEntity<StudentTimelineOverviewResponse> getStudentTimelineOverview(
            @PathVariable String studentId) {
        return studentRegistrationService.getStudentTimelineOverview(studentId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.noContent().build());
    }

    @GetMapping("/students-with-assignments")
    public ResponseEntity<PaginationResponse<StudentWithAssignmentsResponse>> getStudentsWithAssignments(
            @RequestParam(name = "cohortId") String cohortId,
            @RequestParam(name = "majorId") String majorId,
            @RequestParam(name = "keyword", required = false) String keyword,
            @RequestParam(name = "page", defaultValue = AppConstants.PAGE_NUMBER) int page,
            @RequestParam(name = "pageSize", defaultValue = AppConstants.PAGE_SIZE) int pageSize) {
        
        if (keyword != null && !keyword.trim().isEmpty()) {
            return ResponseEntity.ok(
                    studentRegistrationService.getStudentsWithAssignmentsByCohortAndMajorWithKeyword(
                            cohortId, majorId, keyword, page, pageSize)
            );
        }
        
        return ResponseEntity.ok(
                studentRegistrationService.getStudentsWithAssignmentsByCohortAndMajor(cohortId, majorId, page, pageSize)
        );
    }

    @PutMapping("/student/{studentId}/assign-topic")
    public ResponseEntity<Void> assignTopicToStudent(
            @PathVariable String studentId,
            @RequestParam(name = "topicId") String topicId) {
        studentRegistrationService.assignTopicToStudent(studentId, topicId);
        return ResponseEntity.ok().build();
    }

    @PutMapping("/student/{studentId}/thesis-work-direction")
    public ResponseEntity<Void> updateThesisWorkDirection(
            @PathVariable String studentId,
            @RequestParam(name = "thesisWorkDirection") String thesisWorkDirection) {
        studentRegistrationService.updateThesisWorkDirection(studentId, thesisWorkDirection);
        return ResponseEntity.ok().build();
    }
    
}