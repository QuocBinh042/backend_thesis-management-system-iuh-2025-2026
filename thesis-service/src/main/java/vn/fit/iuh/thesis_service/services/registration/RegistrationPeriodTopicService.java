package vn.fit.iuh.thesis_service.services.registration;


import vn.fit.iuh.thesis_service.dtos.request.registration.RegistrationPeriodTopicCreateRequest;
import vn.fit.iuh.thesis_service.dtos.response.academic.PaginationResponse;
import vn.fit.iuh.thesis_service.dtos.response.registration.RegistrationPeriodTopicCreateResponse;
import vn.fit.iuh.thesis_service.dtos.response.registration.RegistrationPeriodTopicsGetUserByFacultyResponse;
import vn.fit.iuh.thesis_service.dtos.response.registration.RegistrationPeriodTopicsResponse;

import javax.annotation.Nullable;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file RegistrationPeriodTopicService.java
 * @date 7/6/2025 12:36 AM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */

public interface RegistrationPeriodTopicService {
    RegistrationPeriodTopicCreateResponse createRegistrationPeriodTopic(
            RegistrationPeriodTopicCreateRequest registrationPeriodTopicCreateRequest,
            @Nullable String facultyId
    );

    void autoCloseExpiredPeriods();

    PaginationResponse<RegistrationPeriodTopicsResponse> getAllRegistrationPeriodTopics(
            int page,
            int pageSize,
            String sortBy,
            String sortDir,
            @Nullable String facultyId
    );

//    RegistrationPeriodTopicsGetUserByFacultyResponse getRegistrationPeriodTopicsByFacultyId(String facultyId, String sub);
}
