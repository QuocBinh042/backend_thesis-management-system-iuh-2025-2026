package vn.fit.iuh.thesis_service.controllers;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file StudentController.java
 * @date 6/8/2025 5:10 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import vn.fit.iuh.thesis_service.constants.AppConstants;
import vn.fit.iuh.thesis_service.dtos.request.StudentRequest;
import vn.fit.iuh.thesis_service.dtos.response.PaginationResponse;
import vn.fit.iuh.thesis_service.dtos.response.StudentResponse;
import vn.fit.iuh.thesis_service.services.StudentService;

@RestController
@RequestMapping("/api/v1/students")
@RequiredArgsConstructor
public class StudentController {
    private final StudentService studentService;

    @PostMapping
    public ResponseEntity<StudentResponse> create(@RequestBody StudentRequest request) {
        return ResponseEntity.ok(studentService.create(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<StudentResponse> update(@PathVariable String id, @RequestBody StudentRequest request) {
        return ResponseEntity.ok(studentService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable String id) {
        studentService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}")
    public ResponseEntity<StudentResponse> findById(@PathVariable String id) {
        return ResponseEntity.ok(studentService.findById(id));
    }

    @GetMapping
    public ResponseEntity<PaginationResponse<StudentResponse>> findAll(
            @RequestParam(defaultValue = AppConstants.PAGE_NUMBER) int page,
            @RequestParam(defaultValue = AppConstants.PAGE_SIZE) int pageSize) {
        return ResponseEntity.ok(studentService.findAll(page, pageSize));
    }

    @GetMapping("/department/{departmentId}")
    public ResponseEntity<PaginationResponse<StudentResponse>> findByDepartmentId(
            @PathVariable String departmentId,
            @RequestParam(defaultValue = AppConstants.PAGE_NUMBER) int page,
            @RequestParam(defaultValue = AppConstants.PAGE_SIZE) int pageSize) {
        return ResponseEntity.ok(studentService.findByDepartmentId(departmentId, page, pageSize));
    }

    @GetMapping("/cohort/{cohortId}")
    public ResponseEntity<PaginationResponse<StudentResponse>> findByCohortId(
            @PathVariable String cohortId,
            @RequestParam(defaultValue = AppConstants.PAGE_NUMBER) int page,
            @RequestParam(defaultValue = AppConstants.PAGE_SIZE) int pageSize) {
        return ResponseEntity.ok(studentService.findByCohortId(cohortId, page, pageSize));
    }
}
