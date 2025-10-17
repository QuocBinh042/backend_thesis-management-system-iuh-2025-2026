package vn.fit.iuh.thesis_service.controllers.committee;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import vn.fit.iuh.thesis_service.dtos.request.committee.CommitteeMemberRequest;
import vn.fit.iuh.thesis_service.dtos.request.committee.UpdateMemberStatusRequest;
import vn.fit.iuh.thesis_service.dtos.response.committee.CommitteeMemberResponse;
import vn.fit.iuh.thesis_service.dtos.response.committee.CommitteeMemberWithDetailsResponse;
import vn.fit.iuh.thesis_service.dtos.response.user.InstructorInfoResponse;
import vn.fit.iuh.thesis_service.dtos.request.committee.UpdateAvailableSchedulesRequest;
import vn.fit.iuh.thesis_service.dtos.request.committee.BulkUpdateAvailableSchedulesRequest;
import vn.fit.iuh.thesis_service.dtos.response.committee.BulkUpdateAvailableSchedulesResponse;
import vn.fit.iuh.thesis_service.dtos.response.committee.ActiveCommitteeMemberResponse;
import vn.fit.iuh.thesis_service.services.committee.CommitteeMemberService;

import java.util.List;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file CommitteeMemberController.java
 * @date 8/12/2025 10:50 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/committee-members")
public class CommitteeMemberController {

    private final CommitteeMemberService committeeMemberService;

    @PostMapping("/committees/{committeeId}")
    public ResponseEntity<CommitteeMemberResponse> create(
            @PathVariable("committeeId") String committeeId,
            @Valid @RequestBody CommitteeMemberRequest request) {
        return ResponseEntity.ok(committeeMemberService.create(committeeId, request));
    }

    @PutMapping("/committees/{committeeId}/members/{memberId}")
    public ResponseEntity<CommitteeMemberResponse> update(
            @PathVariable("committeeId") String committeeId,
            @PathVariable("memberId") String memberId,
            @Valid @RequestBody CommitteeMemberRequest request) {
        return ResponseEntity.ok(committeeMemberService.update(committeeId, memberId, request));
    }

    @DeleteMapping("/committees/{committeeId}/members/{memberId}")
    public ResponseEntity<Void> delete(
            @PathVariable("committeeId") String committeeId,
            @PathVariable("memberId") String memberId) {
        committeeMemberService.delete(committeeId, memberId);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/committees/{committeeId}/members")
    public ResponseEntity<Void> deleteMultiple(
            @PathVariable("committeeId") String committeeId,
            @RequestBody List<String> memberIds) {
        committeeMemberService.deleteMultiple(committeeId, memberIds);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/committees/{committeeId}/members/{memberId}")
    public ResponseEntity<CommitteeMemberResponse> findById(
            @PathVariable("committeeId") String committeeId,
            @PathVariable("memberId") String memberId) {
        return ResponseEntity.ok(committeeMemberService.findById(committeeId, memberId));
    }

    @GetMapping("/committees/{committeeId}")
    public ResponseEntity<List<CommitteeMemberResponse>> findByCommitteeId(
            @PathVariable("committeeId") String committeeId) {
        return ResponseEntity.ok(committeeMemberService.findByCommitteeId(committeeId));
    }

    @GetMapping("/committees/{committeeId}/details")
    public ResponseEntity<List<InstructorInfoResponse>> getMemberDetails(
            @PathVariable("committeeId") String committeeId) {
        return ResponseEntity.ok(committeeMemberService.getMemberDetails(committeeId));
    }

    @GetMapping("/committees/{committeeId}/details-with-ids")
    public ResponseEntity<List<CommitteeMemberWithDetailsResponse>> getMemberDetailsWithIds(
            @PathVariable("committeeId") String committeeId) {
        return ResponseEntity.ok(committeeMemberService.getMemberDetailsWithIds(committeeId));
    }

    @GetMapping("/committees/{committeeId}/active")
    public ResponseEntity<List<ActiveCommitteeMemberResponse>> getActiveMembers(
            @PathVariable("committeeId") String committeeId) {
        return ResponseEntity.ok(committeeMemberService.getActiveMembers(committeeId));
    }

    @PutMapping("/committees/{committeeId}/members/{memberId}/status")
    public ResponseEntity<CommitteeMemberResponse> updateStatus(
            @PathVariable("committeeId") String committeeId,
            @PathVariable("memberId") String memberId,
            @Valid @RequestBody UpdateMemberStatusRequest request) {
        return ResponseEntity.ok(committeeMemberService.updateStatus(committeeId, memberId, request));
    }

    @PutMapping("/users/{userId}/available-schedules")
    public ResponseEntity<CommitteeMemberResponse> updateAvailableSchedules(
            @PathVariable("userId") String userId,
            @Valid @RequestBody UpdateAvailableSchedulesRequest request) {
        return ResponseEntity.ok(committeeMemberService.updateAvailableSchedules(userId, request));
    }

    @PutMapping("/bulk-available-schedules")
    public ResponseEntity<BulkUpdateAvailableSchedulesResponse> bulkUpdateAvailableSchedules(
            @Valid @RequestBody BulkUpdateAvailableSchedulesRequest request) {
        return ResponseEntity.ok(committeeMemberService.bulkUpdateAvailableSchedules(request));
    }

    @GetMapping("/users/{userId}")
    public ResponseEntity<List<CommitteeMemberResponse>> findByUserId(
            @PathVariable("userId") String userId) {
        return ResponseEntity.ok(committeeMemberService.findByUserId(userId));
    }
}
