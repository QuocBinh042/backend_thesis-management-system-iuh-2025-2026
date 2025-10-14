package vn.fit.iuh.thesis_service.services.committee;

import vn.fit.iuh.thesis_service.dtos.request.committee.AddMembersToCommitteeRequest;
import vn.fit.iuh.thesis_service.dtos.request.committee.CommitteeCreateRequest;
import vn.fit.iuh.thesis_service.dtos.request.committee.CommitteeMemberRequest;
import vn.fit.iuh.thesis_service.dtos.request.committee.UpdateMemberStatusRequest;
import vn.fit.iuh.thesis_service.dtos.response.committee.CommitteeDetailResponse;
import vn.fit.iuh.thesis_service.dtos.response.committee.CommitteeMemberResponse;
import vn.fit.iuh.thesis_service.dtos.response.committee.CommitteeResponse;
import vn.fit.iuh.thesis_service.dtos.response.committee.CommitteeStatisticsResponse;
import vn.fit.iuh.thesis_service.dtos.response.common.DeleteResponse;
import vn.fit.iuh.thesis_service.dtos.response.user.StudentRegistrationDetailResponse;
import vn.fit.iuh.thesis_service.dtos.response.user.InstructorInfoResponse;
import vn.fit.iuh.thesis_service.dtos.response.committee.CommitteeBasicInfo;
import vn.fit.iuh.thesis_service.dtos.response.committee.CommitteeWithMembersResponse;
import vn.fit.iuh.thesis_service.dtos.request.committee.UpdateAvailableSchedulesRequest;
import vn.fit.iuh.thesis_service.dtos.request.committee.BulkUpdateAvailableSchedulesRequest;
import vn.fit.iuh.thesis_service.dtos.response.committee.BulkUpdateAvailableSchedulesResponse;
import vn.fit.iuh.thesis_service.dtos.response.committee.ActiveCommitteeMemberResponse;
import vn.fit.iuh.thesis_service.dtos.response.committee.CommitteeExportDataResponse;

import java.util.List;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file CommitteeService.java
 * @date 8/1/2025 7:24 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
public interface CommitteeService {

    CommitteeResponse create(CommitteeCreateRequest request);

    CommitteeResponse update(String id, CommitteeCreateRequest request);

    DeleteResponse delete(String id);

    CommitteeResponse findById(String id);

    CommitteeStatisticsResponse getStatistics(String period);

    List<CommitteeDetailResponse> findByPeriodId(String periodId);

    void addStudents(String committeeId, List<String> studentIds);

    void removeStudents(String committeeId, List<String> studentIds);

    void addMembers(String committeeId, List<String> memberIds);

    void removeMembers(String committeeId, List<String> memberIds);

    CommitteeResponse addMembersToCommittee(String committeeId, AddMembersToCommitteeRequest request);

    CommitteeResponse addMemberToCommittee(String committeeId, CommitteeMemberRequest memberRequest);

    CommitteeResponse removeMemberFromCommittee(String committeeId, String memberId);

    CommitteeResponse updateMemberStatus(String committeeId, UpdateMemberStatusRequest request);

    CommitteeResponse replaceMember(String committeeId, String oldMemberId, CommitteeMemberRequest newMemberRequest, String reason);

    List<CommitteeMemberResponse> getCommitteeMembers(String committeeId);

    List<InstructorInfoResponse> getCommitteeMemberDetails(String committeeId);

    CommitteeMemberResponse getCommitteeMember(String committeeId, String committeeMemberId);

    List<StudentRegistrationDetailResponse> getStudentDetails(String committeeId);
    
    List<CommitteeBasicInfo> getCommitteesByMemberId(String userId);
    
    List<CommitteeWithMembersResponse> getAllCommitteesWithMembersByPeriod(String periodId);
    
    CommitteeMemberResponse updateAvailableSchedules(String userId, UpdateAvailableSchedulesRequest request);
    
    List<ActiveCommitteeMemberResponse> getActiveCommitteeMembers(String committeeId);
    
    BulkUpdateAvailableSchedulesResponse bulkUpdateAvailableSchedules(BulkUpdateAvailableSchedulesRequest request);

    List<CommitteeExportDataResponse> getExportData(String periodId);
}