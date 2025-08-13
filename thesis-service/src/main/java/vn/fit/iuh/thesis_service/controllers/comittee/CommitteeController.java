package vn.fit.iuh.thesis_service.controllers.comittee;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import vn.fit.iuh.thesis_service.constants.AppConstants;
import vn.fit.iuh.thesis_service.dtos.request.committee.CommitteeFilterRequest;
import vn.fit.iuh.thesis_service.dtos.request.committee.CommitteeRequest;
import vn.fit.iuh.thesis_service.dtos.request.committee.CommitteeStatisticsRequest;
import vn.fit.iuh.thesis_service.dtos.response.academic.PaginationResponse;
import vn.fit.iuh.thesis_service.dtos.response.committee.CommitteeFilterResponse;
import vn.fit.iuh.thesis_service.dtos.response.committee.CommitteeResponse;
import vn.fit.iuh.thesis_service.dtos.response.committee.CommitteeStatisticsResponse;
import vn.fit.iuh.thesis_service.services.committee.CommitteeService;
/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file CommitteeController.java
 * @date 8/12/2025 8:06 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/committees")
public class CommitteeController {

    private final CommitteeService committeeService;

    @PostMapping
    public ResponseEntity<CommitteeResponse> create(@Valid @RequestBody CommitteeRequest request) {
        log.info("Creating new committee for faculty: {}, type: {}, period: {}",
                request.getFacultyId(), request.getType(), request.getPeriod());
        return ResponseEntity.ok(committeeService.create(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<CommitteeResponse> update(
            @PathVariable("id") String id,
            @Valid @RequestBody CommitteeRequest request) {
        log.info("Updating committee with id: {}", id);
        return ResponseEntity.ok(committeeService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable("id") String id) {
        log.info("Deleting committee with id: {}", id);
        committeeService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}")
    public ResponseEntity<CommitteeResponse> findById(@PathVariable("id") String id) {
        log.info("Finding committee with id: {}", id);
        return ResponseEntity.ok(committeeService.findById(id));
    }

    @GetMapping
    public ResponseEntity<PaginationResponse<CommitteeResponse>> findAll(
            @RequestParam(defaultValue = AppConstants.PAGE_NUMBER) int page,
            @RequestParam(defaultValue = AppConstants.PAGE_SIZE) int pageSize) {
        log.info("Finding all committees with page: {}, size: {}", page, pageSize);
        return ResponseEntity.ok(committeeService.findAll(page, pageSize));
    }

    @PostMapping("/filter")
    public ResponseEntity<PaginationResponse<CommitteeFilterResponse>> findCommitteesWithFilters(
            @RequestBody CommitteeFilterRequest filterRequest,
            @RequestParam(defaultValue = AppConstants.PAGE_NUMBER) int page,
            @RequestParam(defaultValue = AppConstants.PAGE_SIZE) int pageSize) {

        log.info("Finding committees with filters - filterRequest: {}, page: {}, size: {}",
                filterRequest, page, pageSize);

        return ResponseEntity.ok(committeeService.findCommitteesWithFilters(
                filterRequest, page, pageSize));
    }

    @PostMapping("/statistics")
    public ResponseEntity<CommitteeStatisticsResponse> getStatistics(
            @RequestBody CommitteeStatisticsRequest request) {

        log.info("Getting committee statistics with request: {}", request);

        return ResponseEntity.ok(committeeService.getStatistics(request));
    }
}