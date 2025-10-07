package vn.fit.iuh.thesis_service.services.committee;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.fit.iuh.thesis_service.constants.enums.MemberStatus;
import vn.fit.iuh.thesis_service.domain.committee.Committee;
import vn.fit.iuh.thesis_service.domain.committee.CommitteeMember;
import vn.fit.iuh.thesis_service.dtos.request.committee.AddMembersToCommitteeRequest;
import vn.fit.iuh.thesis_service.dtos.request.committee.CommitteeMemberRequest;
import vn.fit.iuh.thesis_service.dtos.request.committee.UpdateMemberStatusRequest;
import vn.fit.iuh.thesis_service.dtos.response.committee.CommitteeMemberResponse;
import vn.fit.iuh.thesis_service.dtos.response.committee.CommitteeResponse;
import vn.fit.iuh.thesis_service.exceptions.ResourceNotFoundException;
import vn.fit.iuh.thesis_service.exceptions.ValidationException;
import vn.fit.iuh.thesis_service.mappers.committee.CommitteeMapper;
import vn.fit.iuh.thesis_service.mappers.committee.CommitteeMemberMapper;
import vn.fit.iuh.thesis_service.repositories.committee.CommitteeRepository;

import java.time.LocalDateTime;
import java.util.List;
/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file CommitteeMemberServiceImpl.java
 * @date 8/12/2025 8:49 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CommitteeMemberServiceImpl implements CommitteeMemberService {

    private final CommitteeRepository committeeRepository;
    private final CommitteeMapper committeeMapper;
    private final CommitteeMemberMapper committeeMemberMapper;

    @Override
    @Transactional
    public CommitteeResponse addMembersToCommittee(String committeeId, AddMembersToCommitteeRequest request) {
        log.info("[ADD-MEMBERS] Adding {} members to committee {}",
                request.getMembers().size(), committeeId);

        Committee committee = findCommitteeById(committeeId);

        for (CommitteeMemberRequest memberRequest : request.getMembers()) {
            validateMemberNotExists(committee, memberRequest.getMemberId());
            CommitteeMember member = committeeMemberMapper.toEntity(memberRequest);
            committee.getMembers().add(member);
        }

        Committee saved = committeeRepository.save(committee);
        log.info("[ADD-MEMBERS] Successfully added members to committee {}", committeeId);

        return committeeMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public CommitteeResponse addMemberToCommittee(String committeeId, CommitteeMemberRequest memberRequest) {
        log.info("[ADD-MEMBER] Adding member {} to committee {}",
                memberRequest.getMemberId(), committeeId);

        Committee committee = findCommitteeById(committeeId);
        validateMemberNotExists(committee, memberRequest.getMemberId());

        CommitteeMember member = committeeMemberMapper.toEntity(memberRequest);
        committee.getMembers().add(member);

        Committee saved = committeeRepository.save(committee);
        log.info("[ADD-MEMBER] Successfully added member to committee {}", committeeId);

        return committeeMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public CommitteeResponse removeMemberFromCommittee(String committeeId, String memberId) {
        log.info("[REMOVE-MEMBER] Removing member {} from committee {}", memberId, committeeId);

        Committee committee = findCommitteeById(committeeId);

        boolean removed = committee.getMembers().removeIf(member ->
                member.getMemberId().equals(memberId));

        if (!removed) {
            throw new ResourceNotFoundException("Member", "memberId", memberId);
        }

        Committee saved = committeeRepository.save(committee);
        log.info("[REMOVE-MEMBER] Successfully removed member from committee {}", committeeId);

        return committeeMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public CommitteeResponse updateMemberStatus(String committeeId, UpdateMemberStatusRequest request) {
        log.info("[UPDATE-STATUS] Updating member {} status in committee {} to {}",
                request.getMemberId(), committeeId, request.getStatus());

        Committee committee = findCommitteeById(committeeId);
        CommitteeMember member = findMemberInCommittee(committee, request.getMemberId());

        member.setStatus(request.getStatus());
        member.setNotes(request.getNotes());

        if (request.getStatus() == MemberStatus.CONFIRMED) {
            member.setConfirmedAt(LocalDateTime.now());
        }

        if (request.getReplacementReason() != null) {
            member.setReplacementReason(request.getReplacementReason());
        }

        if (request.getReplacedBy() != null) {
            member.setReplacedBy(request.getReplacedBy());
        }

        Committee saved = committeeRepository.save(committee);
        log.info("[UPDATE-STATUS] Successfully updated member status in committee {}", committeeId);

        return committeeMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public CommitteeResponse replaceMember(String committeeId, String oldMemberId,
                                           CommitteeMemberRequest newMemberRequest, String reason) {
        log.info("[REPLACE-MEMBER] Replacing member {} with {} in committee {}",
                oldMemberId, newMemberRequest.getMemberId(), committeeId);

        Committee committee = findCommitteeById(committeeId);
        CommitteeMember oldMember = findMemberInCommittee(committee, oldMemberId);

        oldMember.setStatus(MemberStatus.REPLACED);
        oldMember.setReplacementReason(reason);
        oldMember.setReplacedBy(newMemberRequest.getMemberId());

        validateMemberNotExists(committee, newMemberRequest.getMemberId());
        CommitteeMember newMember = committeeMemberMapper.toEntity(newMemberRequest);
        committee.getMembers().add(newMember);

        Committee saved = committeeRepository.save(committee);
        log.info("[REPLACE-MEMBER] Successfully replaced member in committee {}", committeeId);

        return committeeMapper.toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CommitteeMemberResponse> getCommitteeMembers(String committeeId) {
        log.info("[GET-MEMBERS] Getting all members of committee {}", committeeId);

        Committee committee = findCommitteeById(committeeId);

        return committee.getMembers().stream()
                .map(committeeMemberMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public CommitteeMemberResponse getCommitteeMember(String committeeId, String memberId) {
        log.info("[GET-MEMBER] Getting member {} from committee {}", memberId, committeeId);

        Committee committee = findCommitteeById(committeeId);
        CommitteeMember member = findMemberInCommittee(committee, memberId);

        return committeeMemberMapper.toResponse(member);
    }

    private Committee findCommitteeById(String committeeId) {
        return committeeRepository.findById(committeeId)
                .orElseThrow(() -> new ResourceNotFoundException("Committee", "id", committeeId));
    }

    private CommitteeMember findMemberInCommittee(Committee committee, String memberId) {
        return committee.getMembers().stream()
                .filter(member -> member.getMemberId().equals(memberId))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Member", "memberId", memberId));
    }

    private void validateMemberNotExists(Committee committee, String memberId) {
        boolean exists = committee.getMembers().stream()
                .anyMatch(member -> member.getMemberId().equals(memberId));

        if (exists) {
            throw new ValidationException("Member " + memberId + " already exists in committee");
        }
    }
}