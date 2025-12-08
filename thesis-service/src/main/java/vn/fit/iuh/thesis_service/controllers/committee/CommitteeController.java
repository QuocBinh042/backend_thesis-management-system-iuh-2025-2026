package vn.fit.iuh.thesis_service.controllers.committee;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import vn.fit.iuh.thesis_service.dtos.request.committee.CommitteeCreateRequest;
import vn.fit.iuh.thesis_service.dtos.response.committee.CommitteeDetailResponse;
import vn.fit.iuh.thesis_service.dtos.response.committee.CommitteeResponse;
import vn.fit.iuh.thesis_service.dtos.response.committee.CommitteeStatisticsResponse;
import vn.fit.iuh.thesis_service.dtos.response.common.DeleteResponse;
import vn.fit.iuh.thesis_service.dtos.response.user.InstructorInfoResponse;
import vn.fit.iuh.thesis_service.dtos.response.committee.CommitteeBasicInfo;
import vn.fit.iuh.thesis_service.dtos.response.user.StudentRegistrationDetailResponse;
import vn.fit.iuh.thesis_service.dtos.request.committee.UpdateAvailableSchedulesRequest;
import vn.fit.iuh.thesis_service.dtos.request.committee.BulkUpdateAvailableSchedulesRequest;
import vn.fit.iuh.thesis_service.dtos.response.committee.CommitteeMemberResponse;
import vn.fit.iuh.thesis_service.dtos.response.committee.BulkUpdateAvailableSchedulesResponse;
import vn.fit.iuh.thesis_service.dtos.response.committee.ActiveCommitteeMemberResponse;
import vn.fit.iuh.thesis_service.dtos.response.committee.CommitteeExportDataResponse;
import vn.fit.iuh.thesis_service.dtos.response.committee.PeriodStudentResultsResponse;
import vn.fit.iuh.thesis_service.dtos.response.committee.InstructorCommitteeResponse;
import vn.fit.iuh.thesis_service.dtos.response.committee.InstructorCommitteeSummaryResponse;
import vn.fit.iuh.thesis_service.dtos.response.committee.InstructorCommitteeDetailResponse;
import vn.fit.iuh.thesis_service.services.committee.CommitteeService;

import java.util.List;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file CommitteeController.java
 * @date 8/12/2025 8:06 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/committees")
public class CommitteeController {

    private final CommitteeService committeeService;

    @PostMapping
    public ResponseEntity<CommitteeResponse> create(@Valid @RequestBody CommitteeCreateRequest request) {
        return ResponseEntity.ok(committeeService.create(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<CommitteeResponse> update(
            @PathVariable("id") String id,
            @Valid @RequestBody CommitteeCreateRequest request) {
        return ResponseEntity.ok(committeeService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<DeleteResponse> delete(@PathVariable("id") String id) {
        DeleteResponse response = committeeService.delete(id);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<CommitteeResponse> findById(@PathVariable("id") String id) {
        return ResponseEntity.ok(committeeService.findById(id));
    }

    @GetMapping("/statistics")
    public ResponseEntity<CommitteeStatisticsResponse> getStatistics(
            @RequestParam(name = "period") String period) {
        return ResponseEntity.ok(committeeService.getStatistics(period));
    }

    @GetMapping("/period/{periodId}")
    public ResponseEntity<List<CommitteeDetailResponse>> findByPeriodId(@PathVariable String periodId) {
        return ResponseEntity.ok(committeeService.findByPeriodId(periodId));
    }

    @PostMapping("/{id}/students")
    public ResponseEntity<Void> addStudents(
            @PathVariable("id") String id,
            @RequestBody List<String> studentIds
    ) {
        committeeService.addStudents(id, studentIds);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/students")
    public ResponseEntity<List<StudentRegistrationDetailResponse>> getCommitteeStudentDetails(
            @PathVariable("id") String id
    ) {
        return ResponseEntity.ok(committeeService.getStudentDetails(id));
    }

    @DeleteMapping("/{id}/students")
    public ResponseEntity<Void> removeStudents(
            @PathVariable("id") String id,
            @RequestBody List<String> studentIds
    ) {
        committeeService.removeStudents(id, studentIds);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/members")
    public ResponseEntity<Void> addMembers(
            @PathVariable("id") String id,
            @RequestBody List<String> memberIds
    ) {
        committeeService.addMembers(id, memberIds);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{id}/members")
    public ResponseEntity<Void> removeMembers(
            @PathVariable("id") String id,
            @RequestBody List<String> memberIds
    ) {
        committeeService.removeMembers(id, memberIds);
        return ResponseEntity.noContent().build();
    }
    
    @GetMapping("/members/{userId}")
    public ResponseEntity<List<CommitteeBasicInfo>> getCommitteesByMemberId(
            @PathVariable("userId") String userId
    ) {
        return ResponseEntity.ok(committeeService.getCommitteesByMemberId(userId));
    }

    @GetMapping("/export/{periodId}")
    public ResponseEntity<List<CommitteeExportDataResponse>> getExportData(
            @PathVariable("periodId") String periodId
    ) {
        return ResponseEntity.ok(committeeService.getExportData(periodId));
    }
    
    @GetMapping("/student-results/{periodId}")
    public ResponseEntity<PeriodStudentResultsResponse> getStudentResults(
            @PathVariable("periodId") String periodId
    ) {
        return ResponseEntity.ok(committeeService.getStudentResultsForPeriod(periodId));
    }
    
    @GetMapping("/my-committees")
    public ResponseEntity<List<InstructorCommitteeSummaryResponse>> getMyCommittees() {
        return ResponseEntity.ok(committeeService.getMyCommittees());
    }
    
    @GetMapping("/my-committees/{committeeId}/detail")
    public ResponseEntity<InstructorCommitteeDetailResponse> getMyCommitteeDetail(
            @PathVariable("committeeId") String committeeId,
            @RequestParam(value = "memberId", required = false) String memberId) {
        return ResponseEntity.ok(committeeService.getMyCommitteeDetail(committeeId, memberId));
    }
}