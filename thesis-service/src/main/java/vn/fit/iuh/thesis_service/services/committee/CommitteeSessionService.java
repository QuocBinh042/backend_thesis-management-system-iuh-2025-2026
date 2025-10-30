package vn.fit.iuh.thesis_service.services.committee;

import vn.fit.iuh.thesis_service.dtos.request.committee.CommitteeSessionCreateRequest;
import vn.fit.iuh.thesis_service.dtos.request.committee.CommitteeSessionUpdateRequest;
import vn.fit.iuh.thesis_service.dtos.request.committee.BulkUpdateSessionResultRequest;
import vn.fit.iuh.thesis_service.dtos.response.committee.BulkUpdateSessionResultResponse;
import vn.fit.iuh.thesis_service.dtos.response.committee.CommitteeSessionResponse;
import vn.fit.iuh.thesis_service.dtos.response.common.PaginationResponse;
import vn.fit.iuh.thesis_service.domain.committee.RoleAssignment;

import java.util.List;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file CommitteeSessionService.java
 * @date 8/1/2025 7:24 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */

public interface CommitteeSessionService {

    CommitteeSessionResponse create(CommitteeSessionCreateRequest request);

    CommitteeSessionResponse update(String sessionId, CommitteeSessionUpdateRequest request);

    void delete(String sessionId);

    CommitteeSessionResponse findById(String sessionId);

    PaginationResponse<CommitteeSessionResponse> findAll(int page, int pageSize);

    List<CommitteeSessionResponse> findByStudentId(String studentId);

    PaginationResponse<CommitteeSessionResponse> findByStudentId(String studentId, int page, int pageSize);

    CommitteeSessionResponse updateRoleAssignments(String committeeId, String studentId, List<RoleAssignment> roleAssignments);

    boolean existsByCommitteeAndStudent(String committeeId, String studentId);

    CommitteeSessionResponse findByCommitteeAndStudent(String committeeId, String studentId);

    List<CommitteeSessionResponse> findByCommitteeId(String committeeId);

    BulkUpdateSessionResultResponse bulkUpdateSessionResult(BulkUpdateSessionResultRequest request);

    BulkUpdateSessionResultResponse bulkUpdateMemberScores(String committeeId, java.util.List<vn.fit.iuh.thesis_service.dtos.request.committee.BulkUpdateMemberScoresRequest.StudentMemberScores> studentScores);
}