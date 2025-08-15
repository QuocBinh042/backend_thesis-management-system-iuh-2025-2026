package vn.fit.iuh.thesis_service.services.registration;


import vn.fit.iuh.thesis_service.dtos.request.registration.TopicRegistrationCreateRequest;
import vn.fit.iuh.thesis_service.dtos.request.registration.TopicRegistrationUpdateRequest;
import vn.fit.iuh.thesis_service.dtos.response.registration.TopicRegistrationCreateResponse;
import vn.fit.iuh.thesis_service.dtos.response.registration.TopicRegistrationUpdateResponse;

import java.util.List;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file TopicRegistration.java
 * @date 7/8/2025 4:44 AM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */

public interface TopicRegistrationService {
    TopicRegistrationCreateResponse createTopicRegistration(TopicRegistrationCreateRequest request);

    List<TopicRegistrationCreateResponse> getTopicRegistrationById(String studentId);

    TopicRegistrationUpdateResponse updateTopicRegistration(TopicRegistrationUpdateRequest request);
}
