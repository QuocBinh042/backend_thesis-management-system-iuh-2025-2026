package vn.fit.iuh.thesis_service.controllers;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import vn.fit.iuh.thesis_service.dtos.request.FacultyRequest;
import vn.fit.iuh.thesis_service.dtos.response.FacultyResponse;
import vn.fit.iuh.thesis_service.dtos.response.PaginationResponse;
import vn.fit.iuh.thesis_service.services.FacultyService;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file FacultyController.java
 * @date 6/12/2025 3:11 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */

@RestController
@RequestMapping("/api/faculties")
@RequiredArgsConstructor
public class FacultyController {
    private final FacultyService facultyService;

    @PostMapping
    public ResponseEntity<FacultyResponse> create(@RequestBody FacultyRequest request) {
        return ResponseEntity.ok(facultyService.create(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<FacultyResponse> update(@PathVariable String id, @RequestBody FacultyRequest request) {
        return ResponseEntity.ok(facultyService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable String id) {
        facultyService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}")
    public ResponseEntity<FacultyResponse> findById(@PathVariable String id) {
        return ResponseEntity.ok(facultyService.findById(id));
    }

    @GetMapping
    public ResponseEntity<PaginationResponse<FacultyResponse>> findAll(@RequestParam(defaultValue = "0") int page,
                                                                      @RequestParam(defaultValue = "10") int pageSize) {
        return ResponseEntity.ok(facultyService.findAll(page, pageSize));
    }
} 