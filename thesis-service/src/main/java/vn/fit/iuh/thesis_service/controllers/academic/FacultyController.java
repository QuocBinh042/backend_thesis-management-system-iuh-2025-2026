package vn.fit.iuh.thesis_service.controllers.academic;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import vn.fit.iuh.thesis_service.constants.AppConstants;
import vn.fit.iuh.thesis_service.dtos.request.academic.FacultyRequest;
import vn.fit.iuh.thesis_service.dtos.response.academic.FacultyResponse;
import vn.fit.iuh.thesis_service.dtos.response.academic.FacultySelectOptionsResponse;
import vn.fit.iuh.thesis_service.dtos.response.academic.PaginationResponse;
import vn.fit.iuh.thesis_service.services.academic.FacultyService;

import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file FacultyController.java
 * @date 6/12/2025 3:11 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Slf4j
@RestController
@RequestMapping("/faculties")
@RequiredArgsConstructor
public class FacultyController {
    private final FacultyService facultyService;

    @PostMapping
    public ResponseEntity<FacultyResponse> create(@Valid @RequestBody FacultyRequest request) {
        log.info("Creating new faculty with code: {}", request.getCode());
        return ResponseEntity.ok(facultyService.create(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<FacultyResponse> update(
            @PathVariable("id") String id,
            @Valid @RequestBody FacultyRequest request) {
        log.info("Updating faculty with id: {}", id);
        FacultyResponse updated = facultyService.update(id, request);
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String,String>> delete(@PathVariable("id") String id) {
        log.info("Deleting faculty with id: {}", id);
        facultyService.delete(id);
        Map<String,String> body = Collections.singletonMap("message", "Xóa khoa thành công");
        return ResponseEntity.ok() .body(body);
    }

    @GetMapping("/{id}")
    public ResponseEntity<FacultyResponse> findById(@PathVariable("id") String id)  {
        log.info("Finding faculty with id: {}", id);
        return ResponseEntity.ok(facultyService.findById(id));
    }

    @GetMapping
    public ResponseEntity<PaginationResponse<FacultyResponse>> findAll(
            @RequestParam(name = "page", defaultValue = AppConstants.PAGE_NUMBER) int page,
            @RequestParam(name = "pageSize", defaultValue = AppConstants.PAGE_SIZE) int pageSize) {
        log.info("Finding all faculties with page: {}, size: {}", page, pageSize);

        return ResponseEntity.ok(facultyService.findAll(page, pageSize));
    }

    @GetMapping("/search")
    public ResponseEntity<PaginationResponse<FacultyResponse>> search(
            @RequestParam(name = "isActive", required = false) Boolean isActive,
            @RequestParam(name = "keyword", required = false) String keyword,
            @RequestParam(name = "page", defaultValue = AppConstants.PAGE_NUMBER) int page,
            @RequestParam(name = "pageSize", defaultValue = AppConstants.PAGE_SIZE) int pageSize) {
        log.info("Searching faculties with isActive: {}, keyword: {}, page: {}, size: {}",
                isActive, keyword, page, pageSize);
        return ResponseEntity.ok(facultyService.search(isActive, keyword, page, pageSize));
    }

    @GetMapping("/select-options")
    public ResponseEntity<List<FacultySelectOptionsResponse>> findSelectOptions() {
        return ResponseEntity.ok(facultyService.findSelectOptions());
    }
} 