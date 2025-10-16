package vn.fit.iuh.thesis_service.services.committee;

import vn.fit.iuh.thesis_service.dtos.request.committee.CommitteeMemberRequest;
import vn.fit.iuh.thesis_service.dtos.request.committee.UpdateMemberStatusRequest;
import vn.fit.iuh.thesis_service.dtos.response.committee.CommitteeMemberResponse;
import vn.fit.iuh.thesis_service.dtos.response.committee.CommitteeMemberWithDetailsResponse;
import vn.fit.iuh.thesis_service.dtos.response.user.InstructorInfoResponse;
import vn.fit.iuh.thesis_service.dtos.request.committee.UpdateAvailableSchedulesRequest;
import vn.fit.iuh.thesis_service.dtos.request.committee.BulkUpdateAvailableSchedulesRequest;
import vn.fit.iuh.thesis_service.dtos.response.committee.BulkUpdateAvailableSchedulesResponse;
import vn.fit.iuh.thesis_service.dtos.response.committee.ActiveCommitteeMemberResponse;

import java.util.List;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file CommitteeMemberService.java
 * @date 8/12/2025 10:45 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
public interface CommitteeMemberService {

    CommitteeMemberResponse create(String committeeId, CommitteeMemberRequest request);

    CommitteeMemberResponse update(String committeeId, String memberId, CommitteeMemberRequest request);

    void delete(String committeeId, String memberId);

    void deleteMultiple(String committeeId, List<String> memberIds);

    CommitteeMemberResponse findById(String committeeId, String memberId);

    List<CommitteeMemberResponse> findByCommitteeId(String committeeId);

    List<InstructorInfoResponse> getMemberDetails(String committeeId);

    List<CommitteeMemberWithDetailsResponse> getMemberDetailsWithIds(String committeeId);

    List<ActiveCommitteeMemberResponse> getActiveMembers(String committeeId);

    CommitteeMemberResponse updateStatus(String committeeId, String memberId, UpdateMemberStatusRequest request);

    CommitteeMemberResponse updateAvailableSchedules(String userId, UpdateAvailableSchedulesRequest request);

    BulkUpdateAvailableSchedulesResponse bulkUpdateAvailableSchedules(BulkUpdateAvailableSchedulesRequest request);

    List<CommitteeMemberResponse> findByUserId(String userId);

    // Internal methods for sharing logic with CommitteeService
    void addMembersInternal(String committeeId, List<String> userIds);
    
    void deleteMembersInternal(String committeeId, List<String> committeeMemberIds);
}
