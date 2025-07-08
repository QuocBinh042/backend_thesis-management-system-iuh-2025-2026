package vn.fit.iuh.thesis_service.services;


import vn.fit.iuh.thesis_service.dtos.request.InstructorAppendInstructorsToPeriodRequest;
import vn.fit.iuh.thesis_service.dtos.request.InstructorRegistrationPeriodCreateRequest;
import vn.fit.iuh.thesis_service.dtos.request.InstructorRegistrationPeriodUpdateRequest;
import vn.fit.iuh.thesis_service.dtos.request.InstructorRemoveInstructorsToPeriodRequest;
import vn.fit.iuh.thesis_service.dtos.response.InstructorRegistrationPeriodCreateResponse;
import vn.fit.iuh.thesis_service.dtos.response.InstructorRegistrationPeriodFindByIdResponse;
import vn.fit.iuh.thesis_service.dtos.response.InstructorRegistrationPeriodResponse;
import vn.fit.iuh.thesis_service.dtos.response.PaginationResponse;
import vn.fit.iuh.thesis_service.dtos.response.*;

import java.util.List;
import javax.annotation.Nullable;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file InstructorRegistrationPeriod.java
 * @date 6/27/2025 5:16 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */

public interface InstructorRegistrationPeriodService {
    InstructorRegistrationPeriodCreateResponse createInstructorRegistrationPeriodForMaster(
            InstructorRegistrationPeriodCreateRequest request, @Nullable String facultyId);

    PaginationResponse<InstructorRegistrationPeriodResponse> findAll(
            int page, int pageSize, String sortBy, String sortDir, String facultyId);

    InstructorRegistrationPeriodFindByIdResponse findById(String id, int page, int size);

    InstructorRegistrationPeriodCreateResponse appendInstructorsToPeriod(
            InstructorAppendInstructorsToPeriodRequest request);

    InstructorAppendInstructorsToPeriodRequest removeInstructorsFromPeriod(InstructorRemoveInstructorsToPeriodRequest request);

    InstructorAssignmentPeriodResponse getLatestActivePeriodByFaculty(@Nullable String facultyId);

    InstructorRegistrationPeriodUpdateResponse updatePeriod(InstructorRegistrationPeriodUpdateRequest request);

    PaginationResponse<InstructorSupervisorSummaryResponse> getSupervisorsWithStudentCountsByPeriod(String periodId, int page, int pageSize);
}
