package vn.fit.iuh.thesis_service.services;

import vn.fit.iuh.thesis_service.constants.enums.CohortStatus;
import vn.fit.iuh.thesis_service.constants.enums.DegreeLevel;
import vn.fit.iuh.thesis_service.dtos.request.CohortCreateRequest;
import vn.fit.iuh.thesis_service.dtos.request.CohortFindByNameRequest;
import vn.fit.iuh.thesis_service.dtos.request.CohortRequest;
import vn.fit.iuh.thesis_service.dtos.request.UpdateStageTimingRequest;
import vn.fit.iuh.thesis_service.dtos.response.CohortFindByNameResponse;
import vn.fit.iuh.thesis_service.dtos.response.CohortResponse;
import vn.fit.iuh.thesis_service.dtos.response.PaginationResponse;
import vn.fit.iuh.thesis_service.dtos.response.ProgramFindByCohortResponse;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file CohortService.java
 * @date 6/8/2025 4:48 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */

public interface CohortService {

    CohortResponse create(CohortCreateRequest request);

    CohortResponse update(String id, CohortRequest request);

    void delete(String id);

    CohortResponse findById(String id);

    PaginationResponse<CohortResponse> findAll(int page, int pageSize);

    PaginationResponse<CohortResponse> findByIntakeYear(Integer intakeYear, int page, int pageSize);

    CohortFindByNameResponse findByName(CohortFindByNameRequest request);

    ProgramFindByCohortResponse findByProgramByCohortId(String cohortId);

    PaginationResponse<CohortResponse> search(
            Integer intakeFrom,
            Integer intakeTo,
            DegreeLevel degreeLevel,
            CohortStatus status,
            int page,
            int pageSize
    );

    CohortResponse updateStageTiming(String cohortId, String programVersionId, String stageKey, UpdateStageTimingRequest timingRequest);
}
