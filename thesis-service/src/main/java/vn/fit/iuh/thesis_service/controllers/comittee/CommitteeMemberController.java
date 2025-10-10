package vn.fit.iuh.thesis_service.controllers.comittee;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import vn.fit.iuh.thesis_service.dtos.request.committee.AddMembersToCommitteeRequest;
import vn.fit.iuh.thesis_service.dtos.request.committee.CommitteeMemberRequest;
import vn.fit.iuh.thesis_service.dtos.request.committee.UpdateMemberStatusRequest;
import vn.fit.iuh.thesis_service.dtos.response.committee.CommitteeMemberResponse;
import vn.fit.iuh.thesis_service.dtos.response.committee.CommitteeResponse;
import vn.fit.iuh.thesis_service.services.committee.CommitteeService;

import java.util.List;
/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file CommitteeMemberController.java
 * @date 8/12/2025 8:51 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/committees/{committeeId}/members")
public class CommitteeMemberController {

//    private final CommitteeService committeeService;
//
//    @PostMapping("/batch")
//    public ResponseEntity<CommitteeResponse> addMembersToCommittee(
//            @PathVariable String committeeId,
//            @Valid @RequestBody AddMembersToCommitteeRequest request) {
//        log.info("Adding {} members to committee: {}", request.getMembers().size(), committeeId);
//        return ResponseEntity.ok(committeeService.addMembersToCommittee(committeeId, request));
//    }
//
//    @PostMapping
//    public ResponseEntity<CommitteeResponse> addMemberToCommittee(
//            @PathVariable String committeeId,
//            @Valid @RequestBody CommitteeMemberRequest memberRequest) {
//        log.info("Adding member {} to committee: {}", memberRequest.getMemberId(), committeeId);
//        return ResponseEntity.ok(committeeService.addMemberToCommittee(committeeId, memberRequest));
//    }
//
//    @DeleteMapping("/{memberId}")
//    public ResponseEntity<CommitteeResponse> removeMemberFromCommittee(
//            @PathVariable String committeeId,
//            @PathVariable String memberId) {
//        log.info("Removing member {} from committee: {}", memberId, committeeId);
//        return ResponseEntity.ok(committeeService.removeMemberFromCommittee(committeeId, memberId));
//    }
//
//    @PutMapping("/{memberId}/status")
//    public ResponseEntity<CommitteeResponse> updateMemberStatus(
//            @PathVariable String committeeId,
//            @PathVariable String memberId,
//            @Valid @RequestBody UpdateMemberStatusRequest request) {
//        request.setMemberId(memberId);
//        log.info("Updating status of member {} in committee {} to {}",
//                memberId, committeeId, request.getStatus());
//        return ResponseEntity.ok(committeeService.updateMemberStatus(committeeId, request));
//    }
//
//    @PostMapping("/{oldMemberId}/replace")
//    public ResponseEntity<CommitteeResponse> replaceMember(
//            @PathVariable String committeeId,
//            @PathVariable String oldMemberId,
//            @Valid @RequestBody CommitteeMemberRequest newMemberRequest,
//            @RequestParam String reason) {
//        log.info("Replacing member {} with {} in committee {}",
//                oldMemberId, newMemberRequest.getMemberId(), committeeId);
//        return ResponseEntity.ok(committeeService.replaceMember(
//                committeeId, oldMemberId, newMemberRequest, reason));
//    }
//
//    @GetMapping
//    public ResponseEntity<List<CommitteeMemberResponse>> getCommitteeMembers(
//            @PathVariable String committeeId) {
//        log.info("Getting all members of committee: {}", committeeId);
//        return ResponseEntity.ok(committeeService.getCommitteeMembers(committeeId));
//    }
//
//    @GetMapping("/{memberId}")
//    public ResponseEntity<CommitteeMemberResponse> getCommitteeMember(
//            @PathVariable String committeeId,
//            @PathVariable String memberId) {
//        log.info("Getting member {} from committee: {}", memberId, committeeId);
//        return ResponseEntity.ok(committeeService.getCommitteeMember(committeeId, memberId));
//    }
}