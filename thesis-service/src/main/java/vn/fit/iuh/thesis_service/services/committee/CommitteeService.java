package vn.fit.iuh.thesis_service.services.committee;

import vn.fit.iuh.thesis_service.dtos.request.committee.CommitteeCreateRequest;
import vn.fit.iuh.thesis_service.dtos.response.committee.CommitteeDetailResponse;
import vn.fit.iuh.thesis_service.dtos.response.committee.CommitteeResponse;
import vn.fit.iuh.thesis_service.dtos.response.committee.CommitteeStatisticsResponse;
import vn.fit.iuh.thesis_service.dtos.response.common.DeleteResponse;
import vn.fit.iuh.thesis_service.dtos.response.user.StudentRegistrationDetailResponse;
import vn.fit.iuh.thesis_service.dtos.response.committee.CommitteeBasicInfo;
import vn.fit.iuh.thesis_service.dtos.response.committee.CommitteeWithMembersResponse;
import vn.fit.iuh.thesis_service.dtos.response.committee.CommitteeExportDataResponse;
import vn.fit.iuh.thesis_service.dtos.response.committee.PeriodStudentResultsResponse;
import vn.fit.iuh.thesis_service.dtos.response.committee.InstructorCommitteeResponse;
import vn.fit.iuh.thesis_service.dtos.response.committee.InstructorCommitteeSummaryResponse;
import vn.fit.iuh.thesis_service.dtos.response.committee.InstructorCommitteeDetailResponse;
import vn.fit.iuh.thesis_service.dtos.response.committee.CommitteeParticipantStatisticsResponse;
import vn.fit.iuh.thesis_service.dtos.response.committee.CommitteeParticipantListResponse;
import vn.fit.iuh.thesis_service.constants.enums.CommitteeType;
import vn.fit.iuh.thesis_service.constants.enums.DegreeLevel;

import java.time.LocalDate;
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

    List<StudentRegistrationDetailResponse> getStudentDetails(String committeeId);
    
    List<CommitteeBasicInfo> getCommitteesByMemberId(String userId);
    
    List<CommitteeWithMembersResponse> getAllCommitteesWithMembersByPeriod(String periodId);

    List<CommitteeExportDataResponse> getExportData(String periodId);
    
    /**
     * Get student results (passed/failed/pending) for a committee period
     */
    PeriodStudentResultsResponse getStudentResultsForPeriod(String periodId);
    
    /**
     * Get committees for current instructor with summary information
     */
    List<InstructorCommitteeSummaryResponse> getMyCommittees();
    
    /**
     * Get committee detail for current instructor or specified member
     */
    InstructorCommitteeDetailResponse getMyCommitteeDetail(String committeeId, String memberId);
    
    /**
     * Get committee participant statistics summary
     */
    CommitteeParticipantStatisticsResponse getParticipantStatistics(
            DegreeLevel degreeLevel,
            CommitteeType committeeType,
            String cohortId,
            LocalDate fromDate,
            LocalDate toDate
    );
    
    /**
     * Get committee participant list with pagination
     */
    CommitteeParticipantListResponse getParticipantList(
            DegreeLevel degreeLevel,
            CommitteeType committeeType,
            String cohortId,
            LocalDate fromDate,
            LocalDate toDate,
            int page,
            int size
    );
}