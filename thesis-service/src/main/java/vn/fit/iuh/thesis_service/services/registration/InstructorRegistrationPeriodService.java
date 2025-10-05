package vn.fit.iuh.thesis_service.services.registration;


import vn.fit.iuh.thesis_service.dtos.request.registration.InstructorAppendInstructorsToPeriodRequest;
import vn.fit.iuh.thesis_service.dtos.request.registration.InstructorRegistrationPeriodCreateRequest;
import vn.fit.iuh.thesis_service.dtos.request.registration.InstructorRegistrationPeriodUpdateRequest;
import vn.fit.iuh.thesis_service.dtos.request.registration.InstructorRemoveInstructorsToPeriodRequest;
import vn.fit.iuh.thesis_service.dtos.response.registration.*;
import vn.fit.iuh.thesis_service.dtos.response.academic.PaginationResponse;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file InstructorRegistrationPeriodService.java
 * @date 6/27/2025 5:16 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */

public interface InstructorRegistrationPeriodService {
    InstructorRegistrationPeriodCreateResponse createInstructorRegistrationPeriodForMaster(
            InstructorRegistrationPeriodCreateRequest request);

    PaginationResponse<InstructorRegistrationPeriodResponse> findByMajorAndCohort(
            int page, int pageSize, String sortBy, String sortDir, String majorId, String cohortId);

    InstructorRegistrationPeriodFindByIdResponse findById(String id, int page, int size);

    InstructorRegistrationPeriodCreateResponse appendInstructorsToPeriod(
            InstructorAppendInstructorsToPeriodRequest request);

    InstructorAppendInstructorsToPeriodRequest removeInstructorsFromPeriod(InstructorRemoveInstructorsToPeriodRequest request);

    SupervisorAssignmentPeriodResponse getLatestActivePeriodByFaculty();

    InstructorRegistrationPeriodUpdateResponse updatePeriod(InstructorRegistrationPeriodUpdateRequest request);

    PaginationResponse<SupervisorSummaryResponse> getSupervisorsWithStudentCountsByPeriod(String periodId, int page, int pageSize);
} 