package vn.fit.iuh.thesis_service.services.registration;

import vn.fit.iuh.thesis_service.constants.enums.CommitteeType;
import vn.fit.iuh.thesis_service.constants.enums.MasterTrack;
import vn.fit.iuh.thesis_service.dtos.request.registration.CommitteeRegistrationPeriodCreateRequest;
import vn.fit.iuh.thesis_service.dtos.response.common.PaginationResponse;
import vn.fit.iuh.thesis_service.dtos.response.registration.ActiveCommitteePeriodResponse;
import vn.fit.iuh.thesis_service.dtos.response.registration.CommitteeApprovalDetailResponse;
import vn.fit.iuh.thesis_service.dtos.response.registration.CommitteeRegistrationPeriodCreateResponse;
import vn.fit.iuh.thesis_service.dtos.response.registration.CommitteeRegistrationPeriodResponse;
import vn.fit.iuh.thesis_service.dtos.response.registration.CommitteeRegistrationPeriodSelectOptionsResponse;
import vn.fit.iuh.thesis_service.dtos.response.registration.StudentApprovalDetailResponse;
import vn.fit.iuh.thesis_service.dtos.response.registration.StudentAssignTopicInstructorResponse;
import vn.fit.iuh.thesis_service.dtos.response.user.StudentInfoResponse;
import vn.fit.iuh.thesis_service.dtos.response.user.StudentRegistrationDetailResponse;

import java.util.List;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file CommitteeRegistrationPeriodService.java
 * @date 9/7/2025 5:28 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
public interface CommitteeRegistrationPeriodService {
    CommitteeRegistrationPeriodCreateResponse create(CommitteeRegistrationPeriodCreateRequest request);

    CommitteeRegistrationPeriodCreateResponse update(String id, CommitteeRegistrationPeriodCreateRequest request);

    void delete(String id);

    CommitteeRegistrationPeriodResponse findById(String id);

    void addStudentToPeriod(String id, String studentId);

    void removeStudentFromPeriod(String id, String studentId);

    PaginationResponse<CommitteeRegistrationPeriodResponse> searchPeriods(
            int page, int pageSize, String sortBy, String sortDir,
            String majorId, String cohortId, CommitteeType type, MasterTrack masterTrack);

    PaginationResponse<StudentInfoResponse> getStudents(String id, int page, int pageSize, String search);

    List<CommitteeRegistrationPeriodSelectOptionsResponse> findSelectOptionsByMajorAndCohort(String majorId, String cohortId, CommitteeType type);

    List<String> getStudentIdsById(String id);

    List<StudentRegistrationDetailResponse> getStudentDetailsById(String id);

    PaginationResponse<StudentRegistrationDetailResponse> getStudentRegistrationDetailsById(
            String id,
            int page,
            int pageSize,
            String search);

    PaginationResponse<StudentRegistrationDetailResponse> getAvailableStudentRegistrationDetailsById(
            String periodId,
            String excludeCommitteeId,
            int page,
            int pageSize,
            String search);

    PaginationResponse<StudentApprovalDetailResponse> getStudentApprovalsById(
            String id,
            int page,
            int pageSize,
            String search);

    ActiveCommitteePeriodResponse getActiveCommitteePeriodForCurrentStudent(CommitteeType type);

    PaginationResponse<CommitteeApprovalDetailResponse> getCommitteeApprovalsById(
            String periodId,
            int page,
            int pageSize,
            String search);

    PaginationResponse<StudentAssignTopicInstructorResponse> getStudentAssignTopicInstructorById(
            String id,
            int page,
            int pageSize,
            String search);

    /**
     * Get all eligible students for a period (including those already assigned to committees)
     * This is a new endpoint to avoid affecting existing logic
     */
    PaginationResponse<StudentRegistrationDetailResponse> getEligibleStudentsByPeriodId(
            String periodId,
            int page,
            int pageSize,
            String search);

}
