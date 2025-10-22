package vn.fit.iuh.thesis_service.services.academic;

import vn.fit.iuh.thesis_service.dtos.request.academic.ProgramVersionRequest;
import vn.fit.iuh.thesis_service.dtos.response.common.PaginationResponse;
import vn.fit.iuh.thesis_service.dtos.response.academic.ProgramVersionResponse;
import vn.fit.iuh.thesis_service.dtos.response.academic.ProgramVersionListResponse;
import vn.fit.iuh.thesis_service.dtos.response.academic.ProgramVersionBasicResponse;
import vn.fit.iuh.thesis_service.dtos.response.academic.InstructorAssignmentRulesResponse;
import vn.fit.iuh.thesis_service.dtos.response.common.DeleteResponse;
import vn.fit.iuh.thesis_service.dtos.response.committee.CommitteeRulesResponse;
import vn.fit.iuh.thesis_service.constants.enums.StageKey;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file ProgramVersionService.java
 * @date 6/8/2025 4:52 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */

public interface ProgramVersionService {

    ProgramVersionResponse create(ProgramVersionRequest request);

    ProgramVersionResponse update(String id, ProgramVersionRequest request);

    DeleteResponse delete(String id);

    PaginationResponse<ProgramVersionBasicResponse> findByDegreeLevelWithSearch(
            String degreeLevel, String keyword, int page, int pageSize);

    ProgramVersionResponse findById(String id);

    PaginationResponse<ProgramVersionListResponse> findAll(int page, int pageSize);


    PaginationResponse<ProgramVersionResponse> findActiveVersions(int page, int pageSize);

    PaginationResponse<ProgramVersionListResponse> findByDegreeLevel(String degreeLevel, int page, int pageSize);

    ProgramVersionResponse updateStatus(String id, boolean active);

    CommitteeRulesResponse getCommitteeRulesByCohort(String cohortId, StageKey stageKey, String track);

    InstructorAssignmentRulesResponse getInstructorAssignmentRulesByCohort(String cohortId, String track);
}
