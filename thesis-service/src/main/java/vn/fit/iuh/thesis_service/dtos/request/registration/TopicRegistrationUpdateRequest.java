package vn.fit.iuh.thesis_service.dtos.request.registration;

import lombok.Getter;
import lombok.Setter;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file TopicRegistrationUpdateRequest.java
 * @date 7/9/2025 4:38 AM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */

@Getter
@Setter
public class TopicRegistrationUpdateRequest {

    private String studentId;

    private String facultyId;
    
    private String registrationPeriodId;

}
