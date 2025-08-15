package vn.fit.iuh.thesis_service.controllers.registration;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import vn.fit.iuh.thesis_service.constants.AppConstants;
import vn.fit.iuh.thesis_service.dtos.request.registration.StudentRegistrationFilterRequest;
import vn.fit.iuh.thesis_service.dtos.request.registration.StudentRegistrationRequest;
import vn.fit.iuh.thesis_service.dtos.response.academic.PaginationResponse;
import vn.fit.iuh.thesis_service.dtos.response.registration.StudentRegistrationByPeriodResponse;
import vn.fit.iuh.thesis_service.dtos.response.registration.StudentRegistrationOverviewResponse;
import vn.fit.iuh.thesis_service.dtos.response.registration.StudentRegistrationResponse;
import vn.fit.iuh.thesis_service.dtos.response.registration.StudentRegistrationSimpleResponse;
import vn.fit.iuh.thesis_service.services.registration.StudentRegistrationService;

import java.util.List;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file StudentRegistrationController.java
 * @date 8/4/2025 10:55 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Slf4j
@RestController
@RequestMapping("/student-registrations")
@RequiredArgsConstructor
public class StudentRegistrationController {
    private final StudentRegistrationService studentRegistrationService;

    @PostMapping
    public ResponseEntity<StudentRegistrationResponse> create(@RequestBody StudentRegistrationRequest request) {
        log.info("Creating new student registration with studentId: {}", request.getStudentId());
        return ResponseEntity.ok(studentRegistrationService.create(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<StudentRegistrationResponse> update(@PathVariable String id,
                                                              @RequestBody StudentRegistrationRequest request) {
        log.info("Updating student registration with id: {}", id);
        return ResponseEntity.ok(studentRegistrationService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable String id) {
        log.info("Deleting student registration with id: {}", id);
        studentRegistrationService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}")
    public ResponseEntity<StudentRegistrationResponse> findById(@PathVariable String id) {
        log.info("Finding student registration with id: {}", id);
        return ResponseEntity.ok(studentRegistrationService.findById(id));
    }

    @GetMapping
    public ResponseEntity<PaginationResponse<StudentRegistrationResponse>> findAll(
            @RequestParam(defaultValue = AppConstants.PAGE_NUMBER) int page,
            @RequestParam(defaultValue = AppConstants.PAGE_SIZE) int pageSize) {
        log.info("Finding all student registrations with page: {}, pageSize: {}", page, pageSize);
        return ResponseEntity.ok(studentRegistrationService.findAll(page, pageSize));
    }

    @GetMapping("/student/{studentId}")
    public ResponseEntity<List<StudentRegistrationResponse>> findByStudentId(
            @PathVariable("studentId") String studentId) {
        log.info("Finding student registrations for student: {}", studentId);
        return ResponseEntity.ok(studentRegistrationService.findByStudentId(studentId));
    }

    @GetMapping("/overview/{studentId}")
    public ResponseEntity<StudentRegistrationOverviewResponse> getOverviewByStudentId(
            @PathVariable String studentId) {
        log.info("Finding registration overview for studentId: {}", studentId);
        return studentRegistrationService.getOverviewByStudentId(studentId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.noContent().build());
    }

    @GetMapping("/period/{periodId}")
    public ResponseEntity<PaginationResponse<StudentRegistrationByPeriodResponse>> getStudentRegistrationByPeriod(
            @PathVariable String periodId,
            @RequestParam(defaultValue = AppConstants.PAGE_NUMBER) int page,
            @RequestParam(defaultValue = AppConstants.PAGE_SIZE) int pageSize) {
        log.info("Finding student registrations for period: {}, page: {}, pageSize: {}", periodId, page, pageSize);
        return ResponseEntity.ok(studentRegistrationService.getStudentRegistrationByPeriod(periodId, page, pageSize));
    }

    @PostMapping("/filtered")
    public ResponseEntity<PaginationResponse<StudentRegistrationByPeriodResponse>> getStudentRegistrationsWithFilters(
            @RequestBody StudentRegistrationFilterRequest request,
            @RequestParam(defaultValue = AppConstants.PAGE_NUMBER) int page,
            @RequestParam(defaultValue = AppConstants.PAGE_SIZE) int pageSize) {
        log.info("Finding filtered student registrations with request: {}, page: {}, pageSize: {}", request, page, pageSize);
        return ResponseEntity.ok(studentRegistrationService.getStudentRegistrationByPeriodWithFilters(
                request.getPeriodId(),
                request.getStudentRole(),
                request.getFacultyId(),
                page,
                pageSize));
    }

    @GetMapping("/simple/period/{periodId}")
    public ResponseEntity<PaginationResponse<StudentRegistrationSimpleResponse>> getStudentRegistrationSimpleByPeriodWithFilters(
            @PathVariable(required = false) String periodId,
            @RequestParam(required = false) String studentRole,
            @RequestParam(required = false) String facultyId,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int pageSize) {

        PaginationResponse<StudentRegistrationSimpleResponse> response =
                studentRegistrationService.getStudentRegistrationSimpleByPeriodWithFilters(
                        periodId, studentRole, facultyId, page, pageSize);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/simple")
    public ResponseEntity<PaginationResponse<StudentRegistrationSimpleResponse>> getStudentRegistrationSimpleWithFilters(
            @RequestParam(required = false) String periodId,
            @RequestParam(required = false) String studentRole,
            @RequestParam(required = false) String facultyId,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int pageSize) {

        PaginationResponse<StudentRegistrationSimpleResponse> response =
                studentRegistrationService.getStudentRegistrationSimpleByPeriodWithFilters(
                        periodId, studentRole, facultyId, page, pageSize);

        return ResponseEntity.ok(response);
    }
}