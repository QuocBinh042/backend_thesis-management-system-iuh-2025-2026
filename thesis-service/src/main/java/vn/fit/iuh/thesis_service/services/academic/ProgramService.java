package vn.fit.iuh.thesis_service.services.academic;

import vn.fit.iuh.thesis_service.dtos.request.academic.ProgramRequest;
import vn.fit.iuh.thesis_service.dtos.request.academic.ProgramSelectByCohortRequest;
import vn.fit.iuh.thesis_service.dtos.response.academic.PaginationResponse;
import vn.fit.iuh.thesis_service.dtos.response.academic.ProgramResponse;
import vn.fit.iuh.thesis_service.dtos.response.academic.ProgramSelectAllResponse;
import vn.fit.iuh.thesis_service.dtos.response.academic.ProgramSelectByCohortResponse;

import java.util.List;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file ProgramService.java
 * @date 6/4/2025 12:42 AM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */

public interface ProgramService {

    ProgramResponse create(ProgramRequest request);

    ProgramResponse update(String id, ProgramRequest request);

    void delete(String id);

    ProgramResponse findById(String id);

    PaginationResponse<ProgramResponse> findAll(int page, int pageSize);

    PaginationResponse<ProgramResponse> findByDegreeLevel(String degreeLevel, int page, int pageSize);

    List<ProgramSelectAllResponse> findAllSelectAll();

    List<ProgramSelectAllResponse> findAllBySelectAllAndMajorId(String majorId);

    List<ProgramSelectByCohortResponse> findProgramByCohortId(ProgramSelectByCohortRequest request);
}
