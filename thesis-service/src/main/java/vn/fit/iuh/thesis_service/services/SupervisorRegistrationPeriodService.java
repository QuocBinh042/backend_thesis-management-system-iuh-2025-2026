package vn.fit.iuh.thesis_service.services;


import vn.fit.iuh.thesis_service.dtos.request.InstructorAppendInstructorsToPeriodRequest;
import vn.fit.iuh.thesis_service.dtos.request.SupervisorRegistrationPeriodCreateRequest;
import vn.fit.iuh.thesis_service.dtos.request.SupervisorRegistrationPeriodUpdateRequest;
import vn.fit.iuh.thesis_service.dtos.request.InstructorRemoveInstructorsToPeriodRequest;
import vn.fit.iuh.thesis_service.dtos.response.SupervisorRegistrationPeriodCreateResponse;
import vn.fit.iuh.thesis_service.dtos.response.SupervisorRegistrationPeriodFindByIdResponse;
import vn.fit.iuh.thesis_service.dtos.response.SupervisorRegistrationPeriodResponse;
import vn.fit.iuh.thesis_service.dtos.response.PaginationResponse;
import vn.fit.iuh.thesis_service.dtos.response.*;

import java.util.List;
import javax.annotation.Nullable;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file SupervisorRegistrationPeriod.java
 * @date 6/27/2025 5:16 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */

public interface SupervisorRegistrationPeriodService {
    SupervisorRegistrationPeriodCreateResponse createInstructorRegistrationPeriodForMaster(
            SupervisorRegistrationPeriodCreateRequest request, @Nullable String facultyId);

    PaginationResponse<SupervisorRegistrationPeriodResponse> findAll(
            int page, int pageSize, String sortBy, String sortDir, String facultyId);

    SupervisorRegistrationPeriodFindByIdResponse findById(String id, int page, int size);

    SupervisorRegistrationPeriodCreateResponse appendInstructorsToPeriod(
            InstructorAppendInstructorsToPeriodRequest request);

    InstructorAppendInstructorsToPeriodRequest removeInstructorsFromPeriod(InstructorRemoveInstructorsToPeriodRequest request);

    InstructorAssignmentPeriodResponse getLatestActivePeriodByFaculty(@Nullable String facultyId);

    SupervisorRegistrationPeriodUpdateResponse updatePeriod(SupervisorRegistrationPeriodUpdateRequest request);

    PaginationResponse<InstructorSupervisorSummaryResponse> getSupervisorsWithStudentCountsByPeriod(String periodId, int page, int pageSize);
} 