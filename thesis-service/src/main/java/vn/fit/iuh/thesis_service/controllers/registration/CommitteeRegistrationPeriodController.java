package vn.fit.iuh.thesis_service.controllers.registration;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import vn.fit.iuh.thesis_service.constants.AppConstants;
import vn.fit.iuh.thesis_service.constants.enums.CommitteeType;
import vn.fit.iuh.thesis_service.constants.enums.DegreeLevel;
import vn.fit.iuh.thesis_service.constants.enums.MasterTrack;
import vn.fit.iuh.thesis_service.dtos.request.registration.CommitteeRegistrationPeriodCreateRequest;
import vn.fit.iuh.thesis_service.dtos.response.academic.PaginationResponse;
import vn.fit.iuh.thesis_service.dtos.response.registration.CommitteePeriodStudentResponse;
import vn.fit.iuh.thesis_service.dtos.response.registration.CommitteeRegistrationPeriodCreateResponse;
import vn.fit.iuh.thesis_service.dtos.response.registration.CommitteeRegistrationPeriodResponse;
import vn.fit.iuh.thesis_service.services.registration.CommitteeRegistrationPeriodService;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file CommitteeRegistrationPeriodController.java
 * @date 9/7/2025 5:28 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */

@RestController
@RequestMapping("/committee-registration-periods")
@RequiredArgsConstructor
@Slf4j
public class CommitteeRegistrationPeriodController {
    private final CommitteeRegistrationPeriodService committeeRegistrationPeriodService;

    @PostMapping
    public CommitteeRegistrationPeriodCreateResponse create(@RequestBody @Valid CommitteeRegistrationPeriodCreateRequest request) {
        log.info("[CREATE-COMMITTEE-PERIOD][CTRL] Incoming request, name={}, type={}, degreeLevel={}, majorId={}",
                request.getName(), request.getType(), request.getDegreeLevel(), request.getMajorId());
        return committeeRegistrationPeriodService.create(request);
    }

    @PutMapping("/{id}")
    public CommitteeRegistrationPeriodCreateResponse update(
            @PathVariable String id,
            @Valid @RequestBody CommitteeRegistrationPeriodCreateRequest request) {
        log.info("[UPDATE-COMMITTEE-PERIOD][CTRL] id={}, name={}", id, request.getName());
        return committeeRegistrationPeriodService.update(id, request);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable String id) {
        log.info("[DELETE-COMMITTEE-PERIOD][CTRL] id={}", id);
        committeeRegistrationPeriodService.delete(id);
    }

    @GetMapping("/{id}")
    public CommitteeRegistrationPeriodResponse findById(@PathVariable String id) {
        log.info("[FIND-COMMITTEE-PERIOD-BY-ID][CTRL] id={}", id);
        return committeeRegistrationPeriodService.findById(id);
    }

    @PostMapping("/{id}/students")
    public void addStudentToPeriod(
            @PathVariable String id,
            @RequestParam String studentId) {
        log.info("[ADD-STUDENT-TO-PERIOD][CTRL] periodId={}, studentId={}", id, studentId);
        committeeRegistrationPeriodService.addStudentToPeriod(id, studentId);
    }

    @DeleteMapping("/{id}/students")
    public void removeStudentFromPeriod(@PathVariable String id,
                                        @RequestParam String studentId) {
        log.info("[REMOVE-STUDENT-FROM-PERIOD][CTRL] periodId={}, studentId={}", id, studentId);
        committeeRegistrationPeriodService.removeStudentFromPeriod(id, studentId);
    }

    @GetMapping
    public PaginationResponse<CommitteeRegistrationPeriodResponse> searchPeriods(
            @RequestParam(defaultValue = AppConstants.PAGE_NUMBER) int page,
            @RequestParam(defaultValue = AppConstants.PAGE_SIZE) int pageSize,
            @RequestParam(defaultValue = "startDate") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir,
            @RequestParam String majorId,
            @RequestParam DegreeLevel degreeLevel,
            @RequestParam CommitteeType type,
            @RequestParam(required = false) MasterTrack masterTrack) {

        log.info("[SEARCH-COMMITTEE-PERIODS][CTRL] page={}, pageSize={}, sortBy={}, sortDir={}, majorId={}, degreeLevel={}, type={}, masterTrack={}",
                page, pageSize, sortBy, sortDir, majorId, degreeLevel, type, masterTrack);

        return committeeRegistrationPeriodService.searchPeriods(
                page, pageSize, sortBy, sortDir, majorId, degreeLevel, type, masterTrack);
    }

    @GetMapping("/{id}/students")
    public ResponseEntity<PaginationResponse<CommitteePeriodStudentResponse>> getStudents(
            @PathVariable("id") String id,
            @RequestParam(defaultValue = AppConstants.PAGE_NUMBER) int page,
            @RequestParam(defaultValue = AppConstants.PAGE_SIZE) int pageSize,
            @RequestParam(required = false) String search
    ) {
        return ResponseEntity.ok(committeeRegistrationPeriodService.getStudents(id, page, pageSize, search));
    }
}
