package vn.fit.iuh.thesis_service.services.committee;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.fit.iuh.thesis_service.constants.enums.MemberStatus;
import vn.fit.iuh.thesis_service.domain.committee.Committee;
import vn.fit.iuh.thesis_service.domain.committee.CommitteeMember;
import java.time.LocalDate;
import vn.fit.iuh.thesis_service.dtos.request.committee.CommitteeMemberRequest;
import vn.fit.iuh.thesis_service.dtos.request.committee.UpdateMemberStatusRequest;
import vn.fit.iuh.thesis_service.dtos.response.committee.CommitteeMemberResponse;
import vn.fit.iuh.thesis_service.dtos.response.committee.CommitteeMemberWithDetailsResponse;
import vn.fit.iuh.thesis_service.dtos.response.user.InstructorInfoResponse;
import vn.fit.iuh.thesis_service.dtos.request.committee.UpdateAvailableSchedulesRequest;
import vn.fit.iuh.thesis_service.dtos.request.committee.BulkUpdateAvailableSchedulesRequest;
import vn.fit.iuh.thesis_service.dtos.response.committee.BulkUpdateAvailableSchedulesResponse;
import vn.fit.iuh.thesis_service.dtos.response.committee.ActiveCommitteeMemberResponse;
import vn.fit.iuh.thesis_service.dtos.response.committee.AvailableScheduleResponse;
import vn.fit.iuh.thesis_service.exceptions.ResourceNotFoundException;
import vn.fit.iuh.thesis_service.exceptions.ValidationException;
import vn.fit.iuh.thesis_service.mappers.committee.AvailableScheduleMapper;
import vn.fit.iuh.thesis_service.repositories.committee.CommitteeRepository;
import vn.fit.iuh.thesis_service.repositories.committee.CommitteeMemberRepository;
import vn.fit.iuh.thesis_service.services.EstablishmentDecisionHelper;
import vn.fit.iuh.thesis_service.services.UserTransformationService;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file CommitteeMemberServiceImpl.java
 * @date 8/12/2025 10:45 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CommitteeMemberServiceImpl implements CommitteeMemberService {

    private static final String COMMITTEE_MEMBER_ROLE = "COMMITTEE_MEMBER";

    private final CommitteeMemberRepository committeeMemberRepository;
    private final CommitteeRepository committeeRepository;
    private final EstablishmentDecisionHelper establishmentDecisionHelper;
    private final UserTransformationService transformationService;
    private final AvailableScheduleMapper availableScheduleMapper;

    @Override
    @Transactional
    public CommitteeMemberResponse create(String committeeId, CommitteeMemberRequest request) {
        log.info("[CREATE-MEMBER] Creating member for committee {}, userId={}", committeeId, request.getUserId());

        Committee committee = committeeRepository.findById(committeeId)
                .orElseThrow(() -> new ResourceNotFoundException("Committee", "id", committeeId));

        ensureCommitteeRole(request.getUserId());
        validateMemberNotExists(committee, request.getUserId());

        CommitteeMember member = CommitteeMember.builder()
                .committeeId(committeeId)
                .userId(request.getUserId())
                .status(MemberStatus.DRAFT)
                .invitedAt(request.getInvitedAt())
                .notes(request.getNotes())
                .build();

        CommitteeMember savedMember = committeeMemberRepository.save(member);

        if (committee.getMembers() == null) {
            committee.setMembers(new ArrayList<>());
        }
        committee.getMembers().add(savedMember.getId());
        committeeRepository.save(committee);

        log.info("[CREATE-MEMBER] Successfully created member {}, committeeId={}", savedMember.getId(), committeeId);

        return mapToResponse(savedMember);
    }

    @Override
    @Transactional
    public CommitteeMemberResponse update(String committeeId, String memberId, CommitteeMemberRequest request) {
        log.info("[UPDATE-MEMBER] Updating member {} in committee {}", memberId, committeeId);

        CommitteeMember member = committeeMemberRepository.findById(memberId)
                .orElseThrow(() -> new ResourceNotFoundException("CommitteeMember", "id", memberId));

        if (!member.getCommitteeId().equals(committeeId)) {
            throw new ValidationException("Member does not belong to this committee");
        }

        ensureCommitteeRole(request.getUserId());
        member.setUserId(request.getUserId());
        member.setInvitedAt(request.getInvitedAt());
        member.setNotes(request.getNotes());

        CommitteeMember updatedMember = committeeMemberRepository.save(member);

        log.info("[UPDATE-MEMBER] Successfully updated member {}", memberId);

        return mapToResponse(updatedMember);
    }

    @Override
    @Transactional
    public void delete(String committeeId, String memberId) {
        log.info("[DELETE-MEMBER] Deleting member {} from committee {}", memberId, committeeId);

        CommitteeMember member = committeeMemberRepository.findById(memberId)
                .orElseThrow(() -> new ResourceNotFoundException("CommitteeMember", "id", memberId));

        if (!member.getCommitteeId().equals(committeeId)) {
            throw new ValidationException("Member does not belong to this committee");
        }

        Committee committee = committeeRepository.findById(committeeId)
                .orElseThrow(() -> new ResourceNotFoundException("Committee", "id", committeeId));

        committee.getMembers().remove(memberId);
        committeeRepository.save(committee);

        committeeMemberRepository.delete(member);

        log.info("[DELETE-MEMBER] Successfully deleted member {} from committee {}", memberId, committeeId);
    }

    @Override
    @Transactional
    public void deleteMultiple(String committeeId, List<String> memberIds) {
        log.info("[DELETE-MULTIPLE-MEMBERS] Deleting {} members from committee {}", memberIds.size(), committeeId);
        log.info("[DELETE-MULTIPLE-MEMBERS] Member IDs to delete: {}", memberIds);
        deleteMembersInternal(committeeId, memberIds);
        log.info("[DELETE-MULTIPLE-MEMBERS] Successfully deleted members from committee {}", committeeId);
    }

    @Transactional
    public void addMembersInternal(String committeeId, List<String> userIds) {
        log.info("[ADD-MEMBERS-INTERNAL] Adding {} members to committee {}", userIds.size(), committeeId);
        
        Committee committee = committeeRepository.findById(committeeId)
                .orElseThrow(() -> new ResourceNotFoundException("Committee", "id", committeeId));

        if (committee.getMembers() == null) {
            committee.setMembers(new ArrayList<>());
        }
        
        List<String> newCommitteeMemberIds = new ArrayList<>();
        
        for (String userId : userIds) {
            ensureCommitteeRole(userId);
            boolean memberExists = committeeMemberRepository.findByCommitteeIdAndUserId(committeeId, userId).isPresent();
            if (memberExists) {
                log.warn("[ADD-MEMBERS-INTERNAL] User {} already exists in committee {}, skipping", userId, committeeId);
                continue;
            }
            
            CommitteeMember committeeMember = CommitteeMember.builder()
                    .committeeId(committeeId)
                    .userId(userId)
                    .status(MemberStatus.DRAFT)
                    .build();
            CommitteeMember savedMember = committeeMemberRepository.save(committeeMember);
            newCommitteeMemberIds.add(savedMember.getId());
            
            log.info("[ADD-MEMBERS-INTERNAL] Created CommitteeMember record, committeeId={}, userId={}, committeeMemberId={}, status=DRAFT", 
                    committeeId, userId, savedMember.getId());
        }
        
        if (!newCommitteeMemberIds.isEmpty()) {
            Set<String> merged = new HashSet<>(committee.getMembers());
            merged.addAll(newCommitteeMemberIds);
            committee.setMembers(new ArrayList<>(merged));
            committeeRepository.save(committee);
            
            log.info("[ADD-MEMBERS-INTERNAL] Updated committee.members with {} new member IDs", newCommitteeMemberIds.size());
        }
        
        log.info("[ADD-MEMBERS-INTERNAL] Successfully added {} members to committee {}", newCommitteeMemberIds.size(), committeeId);
    }

    @Transactional
    public void deleteMembersInternal(String committeeId, List<String> committeeMemberIds) {
        log.info("[DELETE-MEMBERS-INTERNAL] Deleting {} members from committee {}", committeeMemberIds.size(), committeeId);

        Committee committee = committeeRepository.findById(committeeId)
                .orElseThrow(() -> new ResourceNotFoundException("Committee", "id", committeeId));

        if (committee.getMembers() == null) {
            log.warn("[DELETE-MEMBERS-INTERNAL] Committee {} has no members to remove", committeeId);
            return;
        }

        List<String> deletedMemberIds = new ArrayList<>();
        for (String committeeMemberId : committeeMemberIds) {
            committeeMemberRepository.findById(committeeMemberId)
                    .ifPresent(committeeMember -> {
                        if (committeeId.equals(committeeMember.getCommitteeId())) {
                            committeeMemberRepository.delete(committeeMember);
                            deletedMemberIds.add(committeeMemberId);
                            log.info("[DELETE-MEMBERS-INTERNAL] Deleted CommitteeMember record, committeeId={}, committeeMemberId={}, userId={}", 
                                    committeeId, committeeMemberId, committeeMember.getUserId());
                        } else {
                            log.warn("[DELETE-MEMBERS-INTERNAL] CommitteeMember {} does not belong to committee {}, skipping", 
                                    committeeMemberId, committeeId);
                        }
                    });
        }

        // Step 2: Remove committeeMemberIds from committee.members
        if (!deletedMemberIds.isEmpty()) {
            committee.getMembers().removeAll(deletedMemberIds);
            committeeRepository.save(committee);
            log.info("[DELETE-MEMBERS-INTERNAL] Removed {} member IDs from committee.members", deletedMemberIds.size());
        }

        log.info("[DELETE-MEMBERS-INTERNAL] Successfully deleted {} members from committee {}", deletedMemberIds.size(), committeeId);
    }

    @Override
    @Transactional(readOnly = true)
    public CommitteeMemberResponse findById(String committeeId, String memberId) {
        log.info("[FIND-MEMBER] Finding member {} in committee {}", memberId, committeeId);

        CommitteeMember member = committeeMemberRepository.findById(memberId)
                .orElseThrow(() -> new ResourceNotFoundException("CommitteeMember", "id", memberId));

        if (!member.getCommitteeId().equals(committeeId)) {
            throw new ValidationException("Member does not belong to this committee");
        }

        return mapToResponse(member);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CommitteeMemberResponse> findByCommitteeId(String committeeId) {
        log.info("[FIND-MEMBERS-BY-COMMITTEE] Finding members for committee {}", committeeId);

        List<CommitteeMember> members = committeeMemberRepository.findByCommitteeId(committeeId);

        return members.stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<InstructorInfoResponse> getMemberDetails(String committeeId) {
        log.info("[GET-MEMBER-DETAILS] Getting member details for committee {}", committeeId);

        List<CommitteeMember> members = committeeMemberRepository.findByCommitteeId(committeeId);
        
        LocalDate decisionDate = getEstablishmentDecisionDate(committeeId);
        final LocalDate finalDecisionDate = decisionDate;

        return members.stream()
                .map(member -> {
                    InstructorInfoResponse instructorInfo;
                    if (finalDecisionDate != null) {
                        instructorInfo = transformationService.getInstructorInfoByIdWithSnapshot(member.getUserId(), finalDecisionDate);
                    } else {
                        instructorInfo = transformationService.getInstructorInfoById(member.getUserId());
                    }
                    
                    if (instructorInfo == null) {
                        log.warn("[GET-MEMBER-DETAILS] Instructor info not found for userId={}", member.getUserId());
                        return null;
                    }
                    return instructorInfo;
                })
                .filter(Objects::nonNull)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<CommitteeMemberWithDetailsResponse> getMemberDetailsWithIds(String committeeId) {
        log.info("[GET-MEMBER-DETAILS-WITH-IDS] Getting member details with IDs for committee {}", committeeId);

        List<CommitteeMember> members = committeeMemberRepository.findByCommitteeId(committeeId);
        
        LocalDate decisionDate = getEstablishmentDecisionDate(committeeId);
        final LocalDate finalDecisionDate = decisionDate;

        return members.stream()
                .map(member -> {
                    InstructorInfoResponse instructorInfo;
                    if (finalDecisionDate != null) {
                        instructorInfo = transformationService.getInstructorInfoByIdWithSnapshot(member.getUserId(), finalDecisionDate);
                    } else {
                        instructorInfo = transformationService.getInstructorInfoById(member.getUserId());
                    }
                    
                    if (instructorInfo == null) {
                        log.warn("[GET-MEMBER-DETAILS-WITH-IDS] Instructor info not found for userId={}", member.getUserId());
                        return null;
                    }
                    
                    return CommitteeMemberWithDetailsResponse.builder()
                            .committeeMemberId(member.getId())
                            .userId(member.getUserId())
                            .fullName(instructorInfo.getFullName())
                            .organization(instructorInfo.getOrganization())
                            .email(instructorInfo.getEmail())
                            .phoneNumber(instructorInfo.getPhoneNumber())
                            .degrees(instructorInfo.getDegrees())
                            .isInternal(instructorInfo.getIsInternal())
                            .status(member.getStatus())
                            .invitedAt(member.getInvitedAt())
                            .notes(member.getNotes())
                            .availableSchedules(member.getAvailableSchedules().stream()
                                    .map(availableScheduleMapper::toResponse)
                                    .toList())
                            .build();
                })
                .filter(Objects::nonNull)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ActiveCommitteeMemberResponse> getActiveMembers(String committeeId) {
        log.info("[GET-ACTIVE-MEMBERS] Getting active members for committee {}", committeeId);

        List<CommitteeMember> members = committeeMemberRepository.findByCommitteeId(committeeId);
        
        LocalDate decisionDate = getEstablishmentDecisionDate(committeeId);
        final LocalDate finalDecisionDate = decisionDate;

        return members.stream()
                .map(member -> {
                    InstructorInfoResponse instructorInfo;
                    
                    if (finalDecisionDate != null) {
                        instructorInfo = transformationService.getInstructorInfoByIdWithSnapshot(member.getUserId(), finalDecisionDate);
                    } else {
                        instructorInfo = transformationService.getInstructorInfoById(member.getUserId());
                    }
                    
                    if (instructorInfo == null) {
                        log.warn("[GET-ACTIVE-MEMBERS] Instructor not found for userId: {}", member.getUserId());
                        return null;
                    }
                    
                    ActiveCommitteeMemberResponse response = new ActiveCommitteeMemberResponse();
                    response.setId(member.getId());
                    response.setUserId(member.getUserId());
                    response.setFullName(instructorInfo.getFullName());
                    response.setEmail(instructorInfo.getEmail());
                    response.setPhoneNumber(instructorInfo.getPhoneNumber());
                    response.setOrganization(instructorInfo.getOrganization());
                    response.setIsInternal(instructorInfo.getIsInternal());
                    response.setDegrees(instructorInfo.getDegrees());
                    response.setAvailableSchedules(member.getAvailableSchedules().stream()
                            .map(availableScheduleMapper::toResponse)
                            .toList());
                    return response;
                })
                .filter(Objects::nonNull)
                .toList();
    }

    @Override
    @Transactional
    public CommitteeMemberResponse updateStatus(String committeeId, String memberId, UpdateMemberStatusRequest request) {
        log.info("[UPDATE-MEMBER-STATUS] Updating status for member {} in committee {}", memberId, committeeId);

        CommitteeMember member = committeeMemberRepository.findById(memberId)
                .orElseThrow(() -> new ResourceNotFoundException("CommitteeMember", "id", memberId));

        if (!member.getCommitteeId().equals(committeeId)) {
            throw new ValidationException("Member does not belong to this committee");
        }

        member.setStatus(request.getStatus());
        member.setNotes(request.getNotes());

        CommitteeMember updatedMember = committeeMemberRepository.save(member);

        log.info("[UPDATE-MEMBER-STATUS] Successfully updated status for member {}", memberId);

        return mapToResponse(updatedMember);
    }

    @Override
    @Transactional
    public CommitteeMemberResponse updateAvailableSchedules(String userId, UpdateAvailableSchedulesRequest request) {
        log.info("[UPDATE-AVAILABLE-SCHEDULES] Updating available schedules for user {}", userId);

        List<CommitteeMember> members = committeeMemberRepository.findByUserId(userId);
        if (members.isEmpty()) {
            throw new ResourceNotFoundException("CommitteeMember", "userId", userId);
        }
        CommitteeMember member = members.get(0);

        // Map AvailableScheduleRequest -> AvailableSchedule domain
        List<vn.fit.iuh.thesis_service.domain.committee.AvailableSchedule> availableSchedules = request.getAvailableSchedules().stream()
                .map(availableScheduleMapper::toEntity)
                .toList();
        member.setAvailableSchedules(availableSchedules);
        CommitteeMember updatedMember = committeeMemberRepository.save(member);

        log.info("[UPDATE-AVAILABLE-SCHEDULES] Successfully updated available schedules for user {}", userId);

        return mapToResponse(updatedMember);
    }

    @Override
    @Transactional
    public BulkUpdateAvailableSchedulesResponse bulkUpdateAvailableSchedules(BulkUpdateAvailableSchedulesRequest request) {
        log.info("[BULK-UPDATE-AVAILABLE-SCHEDULES] Bulk updating available schedules for {} members in committee {}", 
                request.getMemberSchedules().size(), request.getCommitteeId());

        List<BulkUpdateAvailableSchedulesResponse.UpdateResult> results = new ArrayList<>();
        int totalUpdated = 0;
        int totalFailed = 0;

        for (BulkUpdateAvailableSchedulesRequest.MemberScheduleUpdate memberSchedule : request.getMemberSchedules()) {
            try {
                CommitteeMember member = committeeMemberRepository.findByCommitteeIdAndUserId(request.getCommitteeId(), memberSchedule.getUserId())
                        .orElseThrow(() -> new ResourceNotFoundException("CommitteeMember", 
                                "committeeId and userId", 
                                request.getCommitteeId() + " and " + memberSchedule.getUserId()));

                // Map AvailableScheduleRequest -> AvailableSchedule domain
                List<vn.fit.iuh.thesis_service.domain.committee.AvailableSchedule> availableSchedules = memberSchedule.getAvailableSchedules().stream()
                        .map(availableScheduleMapper::toEntity)
                        .toList();
                member.setAvailableSchedules(availableSchedules);
                CommitteeMember updatedMember = committeeMemberRepository.save(member);

                CommitteeMemberResponse memberResponse = mapToResponse(updatedMember);

                results.add(new BulkUpdateAvailableSchedulesResponse.UpdateResult(
                        memberSchedule.getUserId(),
                        true,
                        "Successfully updated",
                        memberResponse
                ));
                totalUpdated++;

            } catch (Exception e) {
                log.error("[BULK-UPDATE-AVAILABLE-SCHEDULES] Failed to update member {} in committee {}: {}", 
                        memberSchedule.getUserId(), request.getCommitteeId(), e.getMessage());
                results.add(new BulkUpdateAvailableSchedulesResponse.UpdateResult(
                        memberSchedule.getUserId(),
                        false,
                        e.getMessage(),
                        null
                ));
                totalFailed++;
            }
        }

        log.info("[BULK-UPDATE-AVAILABLE-SCHEDULES] Completed bulk update: {} successful, {} failed", totalUpdated, totalFailed);

        return new BulkUpdateAvailableSchedulesResponse(totalUpdated, totalFailed, results);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CommitteeMemberResponse> findByUserId(String userId) {
        log.info("[FIND-MEMBERS-BY-USER] Finding members for user {}", userId);

        List<CommitteeMember> members = committeeMemberRepository.findByUserId(userId);

        return members.stream()
                .map(this::mapToResponse)
                .toList();
    }

    private CommitteeMemberResponse mapToResponse(CommitteeMember member) {
        CommitteeMemberResponse response = new CommitteeMemberResponse();
        response.setCommitteeId(member.getCommitteeId());
        response.setUserId(member.getUserId());
        response.setStatus(member.getStatus());
        response.setInvitedAt(member.getInvitedAt());
        response.setNotes(member.getNotes());
        List<AvailableScheduleResponse> availableSchedules = member.getAvailableSchedules().stream()
                .map(availableScheduleMapper::toResponse)
                .toList();
        response.setAvailableSchedules(availableSchedules);
        return response;
    }

    private void ensureCommitteeRole(String userId) {
        if (!transformationService.userHasRole(userId, COMMITTEE_MEMBER_ROLE)) {
            throw new ValidationException("Người dùng với ID " + userId
                    + " chưa được cấp quyền COMMITTEE_MEMBER trong hệ thống nhân sự.");
        }
    }

    private LocalDate getEstablishmentDecisionDate(String committeeId) {
        Committee committee = committeeRepository.findById(committeeId).orElse(null);
        
        if (committee == null || committee.getPeriodId() == null) {
            return null;
        }
        
        return establishmentDecisionHelper.getEstablishmentDecisionDate(committee.getPeriodId());
    }

    private void validateMemberNotExists(Committee committee, String userId) {
        boolean memberExists = committeeMemberRepository.findByCommitteeIdAndUserId(committee.getId(), userId).isPresent();
        if (memberExists) {
            log.warn("[VALIDATE-MEMBER] User {} already exists in committee {}", userId, committee.getId());
            throw new ValidationException("User " + userId + " already exists in committee");
        }
        log.debug("[VALIDATE-MEMBER] User {} validation passed for committee {}", userId, committee.getId());
    }
}
