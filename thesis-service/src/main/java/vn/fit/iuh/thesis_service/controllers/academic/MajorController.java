package vn.fit.iuh.thesis_service.controllers.academic;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import vn.fit.iuh.thesis_service.constants.AppConstants;
import vn.fit.iuh.thesis_service.dtos.request.academic.MajorRequest;
import vn.fit.iuh.thesis_service.dtos.response.academic.*;
import vn.fit.iuh.thesis_service.services.academic.MajorService;

import java.util.List;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file MajorController.java
 * @date 6/11/2025 3:11 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/majors")
public class MajorController {
    private final MajorService majorService;

    @PostMapping
    public ResponseEntity<MajorResponse> create(@Valid @RequestBody MajorRequest request) {
        log.info("Creating new major with code: {}", request.getCode());
        return ResponseEntity.ok(majorService.create(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<MajorResponse> update(
            @PathVariable String id,
            @Valid @RequestBody MajorRequest request) {
        log.info("Updating major with id: {}", id);
        return ResponseEntity.ok(majorService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable String id) {
        log.info("Deleting major with id: {}", id);
        majorService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}")
    public ResponseEntity<MajorResponse> findById(@PathVariable("id") String id) {
        log.info("Finding major with id: {}", id);
        return ResponseEntity.ok(majorService.findById(id));
    }

    @GetMapping("/code/{code}")
    public ResponseEntity<MajorResponse> findByCode(@PathVariable("code") String code) {
        log.info("Finding major with code: {}", code);
        return ResponseEntity.ok(majorService.findByCode(code));
    }

    @GetMapping
    public ResponseEntity<PaginationResponse<MajorResponse>> findAll(
            @RequestParam(name = "page", defaultValue = AppConstants.PAGE_NUMBER) int page,
            @RequestParam(name = "pageSize", defaultValue = AppConstants.PAGE_SIZE) int pageSize) {
        log.info("Finding all majors with page: {}, size: {}", page, pageSize);
        return ResponseEntity.ok(majorService.findAll(page, pageSize));
    }

    @GetMapping("/faculty/{facultyId}")
    public ResponseEntity<PaginationResponse<MajorResponse>> findByFacultyId(
            @PathVariable("facultyId") String facultyId,
            @RequestParam(defaultValue = AppConstants.PAGE_NUMBER) int page,
            @RequestParam(defaultValue = AppConstants.PAGE_SIZE) int pageSize) {
        log.info("Finding majors for faculty: {}", facultyId);
        return ResponseEntity.ok(majorService.findByFacultyId(facultyId, page, pageSize));
    }

    @GetMapping("/active/{isActive}")
    public ResponseEntity<PaginationResponse<MajorResponse>> findByIsActive(
            @PathVariable("isActive") Boolean isActive,
            @RequestParam(name = "page", defaultValue = AppConstants.PAGE_NUMBER) int page,
            @RequestParam(name = "pageSize", defaultValue = AppConstants.PAGE_SIZE) int pageSize) {
        log.info("Finding majors with isActive: {}", isActive);
        return ResponseEntity.ok(majorService.findByIsActive(isActive, page, pageSize));
    }

    @GetMapping("/search")
    public ResponseEntity<PaginationResponse<MajorResponse>> search(
            @RequestParam(name = "isActive", required = false) Boolean isActive,
            @RequestParam(name = "keyword", required = false) String keyword,
            @RequestParam(name = "facultyId", required = false) String facultyId,
            @RequestParam(name = "facultyCode", required = false) String facultyCode,
            @RequestParam(name = "page", defaultValue = AppConstants.PAGE_NUMBER) int page,
            @RequestParam(name = "pageSize", defaultValue = AppConstants.PAGE_SIZE) int pageSize) {
        log.info("Searching majors with isActive: {}, keyword: {}, facultyId: {}, facultyCode: {}, page: {}, size: {}",
                isActive, keyword, facultyId, facultyCode, page, pageSize);
        return ResponseEntity.ok(majorService.search(isActive, keyword, facultyId, facultyCode, page, pageSize));
    }

    @GetMapping("/select-options/faculty/{facultyId}")
    public ResponseEntity<List<MajorFindByFacultyIdResponse>> findByFacultyId(
            @PathVariable String facultyId) {
        log.info("Finding majors for faculty with id: {}", facultyId);
        return ResponseEntity.ok(majorService.findByFacultyId(facultyId));
    }


    @GetMapping("/select-options/all/faculty/{facultyId}")
    public ResponseEntity<List<MajorFindByFacultyIdResponse>> findAllByFacultyId(
            @PathVariable String facultyId) {
        log.info("Finding majors for faculty with id: {}", facultyId);
        return ResponseEntity.ok(majorService.findAllByFacultyId(facultyId));
    }

    @GetMapping("/search/code-or-name")
    public ResponseEntity<List<MajorResponse>> findByCodeOrName(
            @RequestParam("keyword") String keyword
    ) {
        log.info("Searching majors by code or name, keyword: {}", keyword);
        return ResponseEntity.ok(majorService.findByCodeOrName(keyword));
    }

    @GetMapping("/select-options")
    public ResponseEntity<List<MajorSelectOptionsResponse>> findSelectOptions() {
        log.info("Finding all majors");
        return ResponseEntity.ok(majorService.findSelectOptions());
    }
}
