package vn.fit.iuh.thesis_service.services.registration;


import vn.fit.iuh.thesis_service.dtos.request.registration.SupervisorAppendInstructorsToPeriodRequest;
import vn.fit.iuh.thesis_service.dtos.request.registration.SupervisorRegistrationPeriodCreateRequest;
import vn.fit.iuh.thesis_service.dtos.request.registration.SupervisorRegistrationPeriodUpdateRequest;
import vn.fit.iuh.thesis_service.dtos.request.registration.SupervisorRemoveInstructorsToPeriodRequest;
import vn.fit.iuh.thesis_service.dtos.response.registration.*;
import vn.fit.iuh.thesis_service.dtos.response.academic.PaginationResponse;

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
            SupervisorAppendInstructorsToPeriodRequest request);

    SupervisorAppendInstructorsToPeriodRequest removeInstructorsFromPeriod(SupervisorRemoveInstructorsToPeriodRequest request);

    SupervisorAssignmentPeriodResponse getLatestActivePeriodByFaculty(@Nullable String facultyId);

    SupervisorRegistrationPeriodUpdateResponse updatePeriod(SupervisorRegistrationPeriodUpdateRequest request);

    PaginationResponse<SupervisorSummaryResponse> getSupervisorsWithStudentCountsByPeriod(String periodId, int page, int pageSize);
} 