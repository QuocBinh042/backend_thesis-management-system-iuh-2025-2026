package vn.fit.iuh.thesis_service.services.registration;


import vn.fit.iuh.thesis_service.dtos.request.registration.InstructorAppendInstructorsToPeriodRequest;
import vn.fit.iuh.thesis_service.dtos.request.registration.InstructorRegistrationPeriodCreateRequest;
import vn.fit.iuh.thesis_service.dtos.request.registration.InstructorRegistrationPeriodUpdateRequest;
import vn.fit.iuh.thesis_service.dtos.request.registration.InstructorRemoveInstructorsToPeriodRequest;
import vn.fit.iuh.thesis_service.dtos.request.registration.InstructorAppendStudentsToPeriodRequest;
import vn.fit.iuh.thesis_service.dtos.request.registration.InstructorRemoveStudentsFromPeriodRequest;
import vn.fit.iuh.thesis_service.dtos.response.registration.*;
import vn.fit.iuh.thesis_service.dtos.response.academic.PaginationResponse;
import vn.fit.iuh.thesis_service.dtos.response.registration.InstructorAssignmentPeriodResponse;
import vn.fit.iuh.thesis_service.dtos.response.user.InstructorInfoResponse;
import vn.fit.iuh.thesis_service.dtos.response.user.StudentInfoResponse;

import java.util.List;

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

    InstructorRegistrationPeriodUpdateResponse updatePeriod(String id, InstructorRegistrationPeriodUpdateRequest request);

    PaginationResponse<InstructorRegistrationPeriodResponse> findByMajorAndCohort(
            int page, int pageSize, String sortBy, String sortDir, String majorId, String cohortId);

    List<InstructorRegistrationPeriodSelectOptionsResponse> findSelectOptionsByMajorAndCohort(
            String majorId, String cohortId);

    InstructorAssignmentPeriodResponse findById(String id, int page, int size);

    InstructorAssignmentPeriodResponse getLatestActivePeriodByFaculty(int page, int size);

    List<String> getStudentsByPeriodId(String periodId);

    PaginationResponse<StudentInfoResponse> getStudentDetailsByPeriodId(String periodId, int page, int pageSize);

    void appendStudentsToPeriod(InstructorAppendStudentsToPeriodRequest request);

    void removeStudentsFromPeriod(InstructorRemoveStudentsFromPeriodRequest request);

    void appendInstructorsToPeriod(InstructorAppendInstructorsToPeriodRequest request);

    void removeInstructorsFromPeriod(InstructorRemoveInstructorsToPeriodRequest request);

    PaginationResponse<InstructorInfoResponse> getSupervisorsWithStudentCountsByPeriod(String periodId, int page, int pageSize);
} 