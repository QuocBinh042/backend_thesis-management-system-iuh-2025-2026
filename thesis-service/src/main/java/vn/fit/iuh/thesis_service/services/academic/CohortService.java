package vn.fit.iuh.thesis_service.services.academic;

import vn.fit.iuh.thesis_service.constants.enums.CohortStatus;
import vn.fit.iuh.thesis_service.constants.enums.DegreeLevel;
import vn.fit.iuh.thesis_service.dtos.request.academic.CohortCreateRequest;
import vn.fit.iuh.thesis_service.dtos.request.academic.CohortFindByNameRequest;
import vn.fit.iuh.thesis_service.dtos.request.academic.CohortRequest;
import vn.fit.iuh.thesis_service.dtos.request.academic.UpdateStageTimingRequest;
import vn.fit.iuh.thesis_service.dtos.response.common.DeleteResponse;
import vn.fit.iuh.thesis_service.dtos.response.academic.CohortCreateResponse;
import vn.fit.iuh.thesis_service.dtos.response.academic.CohortFindByNameResponse;

import vn.fit.iuh.thesis_service.dtos.response.academic.CohortResponse;
import vn.fit.iuh.thesis_service.dtos.response.academic.CohortSelectAllOptionResponse;
import vn.fit.iuh.thesis_service.dtos.response.academic.CohortStageTimingsResponse;
import vn.fit.iuh.thesis_service.dtos.response.common.PaginationResponse;
import vn.fit.iuh.thesis_service.dtos.response.academic.ProgramFindByCohortResponse;
import vn.fit.iuh.thesis_service.dtos.response.academic.CohortFindByDegreeLevelResponse;

import java.util.List;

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

    CohortCreateResponse create(CohortCreateRequest request);

    CohortResponse update(String id, CohortRequest request);

    DeleteResponse delete(String id);

    CohortResponse findById(String id);

    PaginationResponse<CohortResponse> findAll(int page, int pageSize);

    List<CohortFindByNameResponse> findByName(CohortFindByNameRequest request);

    ProgramFindByCohortResponse findByProgramByCohortId(String cohortId);

    PaginationResponse<CohortResponse> search(
            Integer intakeFrom,
            Integer intakeTo,
            DegreeLevel degreeLevel,
            CohortStatus status,
            int page,
            int pageSize
    );

    List<CohortSelectAllOptionResponse> selectAllOptions();

    PaginationResponse<CohortFindByDegreeLevelResponse> findByDegreeLevel(DegreeLevel degreeLevel, int page, int pageSize);
   
    CohortStageTimingsResponse updateStageTiming(String cohortId, String stageKey, UpdateStageTimingRequest timingRequest);
    
    CohortStageTimingsResponse getStageTimings(String cohortId);
}
