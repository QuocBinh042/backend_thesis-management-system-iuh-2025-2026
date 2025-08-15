package vn.fit.iuh.thesis_service.dtos.request.registration;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file TopicRegistrationCreateRequest.java
 * @date 7/8/2025 4:46 AM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */

@Getter
@Setter
public class TopicRegistrationCreateRequest {
    private String studentId;

    private String facultyId;

    private String registrationPeriodId;

    @NotBlank(message = "Tên đề tài không được để trống")
    private String title;

    @NotBlank(message = "Mô tả đề tài không được để trống")
    private String description;
}
