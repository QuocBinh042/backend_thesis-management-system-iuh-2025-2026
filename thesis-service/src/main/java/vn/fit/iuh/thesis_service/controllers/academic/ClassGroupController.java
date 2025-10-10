package vn.fit.iuh.thesis_service.controllers.academic;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import vn.fit.iuh.thesis_service.constants.AppConstants;
import vn.fit.iuh.thesis_service.constants.enums.DegreeLevel;
import vn.fit.iuh.thesis_service.dtos.request.academic.ClassGroupFilterRequest;
import vn.fit.iuh.thesis_service.dtos.request.academic.ClassGroupFindByCohortIdAndMajorIdRequest;
import vn.fit.iuh.thesis_service.dtos.request.academic.ClassGroupFindByCohortIdRequest;
import vn.fit.iuh.thesis_service.dtos.request.academic.ClassGroupRequest;
import vn.fit.iuh.thesis_service.dtos.response.academic.*;
import vn.fit.iuh.thesis_service.dtos.response.common.PaginationResponse;
import vn.fit.iuh.thesis_service.services.academic.ClassGroupService;

import java.util.List;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file ClassGroupController.java
 * @date 6/11/2025 3:11 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/class-groups")
public class ClassGroupController {
    private final ClassGroupService classGroupService;

    @PostMapping
    public ResponseEntity<ClassGroupResponse> create(@Valid @RequestBody ClassGroupRequest request) {
        log.info("Creating new class group with code: {}", request.getCode());
        return ResponseEntity.ok(classGroupService.create(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ClassGroupResponse> update(
            @PathVariable String id,
            @Valid @RequestBody ClassGroupRequest request) {
        log.info("Updating class group with id: {}", id);
        return ResponseEntity.ok(classGroupService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable String id) {
        log.info("Deleting class group with id: {}", id);
        classGroupService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}")
    public ResponseEntity<ClassGroupResponse> findById(@PathVariable String id) {
        log.info("Finding class group with id: {}", id);
        return ResponseEntity.ok(classGroupService.findById(id));
    }

    @GetMapping("/code/{code}")
    public ResponseEntity<ClassGroupResponse> findByCode(@PathVariable String code) {
        log.info("Finding class group with code: {}", code);
        return ResponseEntity.ok( classGroupService.findByCode(code));
    }

    @GetMapping
    public ResponseEntity<PaginationResponse<ClassGroupResponse>> findAll(
            @RequestParam(defaultValue = AppConstants.PAGE_NUMBER) int page,
            @RequestParam(defaultValue = AppConstants.PAGE_SIZE) int pageSize) {
        log.info("Finding all class groups with page: {}, size: {}", page, pageSize);
        return ResponseEntity.ok(classGroupService.findAll(page, pageSize));
    }

    @GetMapping("/cohort/{cohortId}")
    public ResponseEntity<PaginationResponse<ClassGroupResponse>> findByCohortId(
            @PathVariable String cohortId,
            @RequestParam(defaultValue = AppConstants.PAGE_NUMBER) int page,
            @RequestParam(defaultValue = AppConstants.PAGE_SIZE) int pageSize) {
        log.info("Finding class groups for cohort: {}", cohortId);
        return ResponseEntity.ok(classGroupService.findByCohortId(cohortId, page, pageSize));
    }

    @GetMapping("/major/{majorId}")
    public ResponseEntity<PaginationResponse<ClassGroupResponse>> findByMajorId(
            @PathVariable String majorId,
            @RequestParam(defaultValue = AppConstants.PAGE_NUMBER) int page,
            @RequestParam(defaultValue = AppConstants.PAGE_SIZE) int pageSize) {
        log.info("Finding class groups for major: {}", majorId);
        return ResponseEntity.ok(classGroupService.findByMajorId(majorId, page, pageSize));
    }

    @GetMapping("/active/{isActive}")
    public ResponseEntity<PaginationResponse<ClassGroupResponse>> findByIsActive(
            @PathVariable Boolean isActive,
            @RequestParam(defaultValue = AppConstants.PAGE_NUMBER) int page,
            @RequestParam(defaultValue = AppConstants.PAGE_SIZE) int pageSize) {
        log.info("Finding class groups with isActive: {}", isActive);
        return ResponseEntity.ok(classGroupService.findByIsActive(isActive, page, pageSize));
    }

    @GetMapping("/search")
    public ResponseEntity<PaginationResponse<ClassGroupResponse>> search(
            @RequestParam String keyword,
            @RequestParam(defaultValue = AppConstants.PAGE_NUMBER) int page,
            @RequestParam(defaultValue = AppConstants.PAGE_SIZE) int pageSize) {
        log.info("Searching class groups with keyword: {}", keyword);
        return ResponseEntity.ok(classGroupService.search(keyword, page, pageSize));
    }

    @GetMapping("/select-options/majors/{majorCode}")
    public ResponseEntity<List<ClassGroupFindByMajorIdResponse>> selectOptionsByMajorId(
            @PathVariable String majorCode) {
        log.info("Finding class groups for major with majorCode: {}", majorCode);
        return ResponseEntity.ok(classGroupService.findAllByMajorId(majorCode));
    }

    @PostMapping("/select-options/cohorts")
    public ResponseEntity<List<ClassGroupFindByCohortIdResponse>> selectOptionsByCohortId(
            @RequestBody ClassGroupFindByCohortIdRequest classGroupFindByCohortIdRequest
    ) {
        return ResponseEntity.ok(classGroupService.findAllByCohortId(classGroupFindByCohortIdRequest));
    }

    @PostMapping("/select-options-by-cohort-and-major")
    public ResponseEntity<List<ClassGroupFindByCohortIdAndMajorIdResponse>> selectOptionsByCohortAndMajor(
            @RequestBody ClassGroupFindByCohortIdAndMajorIdRequest classGroupFindByCohortIdAndMajorIdRequest) {
        return ResponseEntity.ok(classGroupService.findClassGroupsByCohortIdAndMajorId(classGroupFindByCohortIdAndMajorIdRequest));
    }

    @GetMapping("/filter")
    public ResponseEntity<PaginationResponse<ClassGroupDetailResponse>> findByFilter(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String facultyId,
            @RequestParam(required = false) DegreeLevel degreeLevel,
            @RequestParam(defaultValue = AppConstants.PAGE_NUMBER) int page,
            @RequestParam(defaultValue = AppConstants.PAGE_SIZE) int pageSize) {
        log.info("[FIND-CLASS-GROUPS-BY-FILTER-ENDPOINT] keyword={} facultyId={}, degreeLevel={}, page={}, pageSize={}",
                keyword, facultyId, degreeLevel, page, pageSize);

        ClassGroupFilterRequest request = new ClassGroupFilterRequest(facultyId, degreeLevel,keyword);
        return ResponseEntity.ok(classGroupService.findByFilter(request, page, pageSize));
    }
}
