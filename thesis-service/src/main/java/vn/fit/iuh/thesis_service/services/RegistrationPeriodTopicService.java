package vn.fit.iuh.thesis_service.services;


import vn.fit.iuh.thesis_service.dtos.request.RegistrationPeriodTopicCreateRequest;
import vn.fit.iuh.thesis_service.dtos.response.PaginationResponse;
import vn.fit.iuh.thesis_service.dtos.response.RegistrationPeriodTopicCreateResponse;
import vn.fit.iuh.thesis_service.dtos.response.RegistrationPeriodTopicsGetUserByFacultyResponse;
import vn.fit.iuh.thesis_service.dtos.response.RegistrationPeriodTopicsResponse;

import javax.annotation.Nullable;
import java.util.List;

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

    RegistrationPeriodTopicsGetUserByFacultyResponse getRegistrationPeriodTopicsByFacultyId(String facultyId, String sub);
}
