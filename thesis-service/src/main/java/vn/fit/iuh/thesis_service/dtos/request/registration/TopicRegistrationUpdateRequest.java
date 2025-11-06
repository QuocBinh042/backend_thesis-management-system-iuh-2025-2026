package vn.fit.iuh.thesis_service.dtos.request.registration;

import jakarta.validation.constraints.NotBlank;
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

    @NotBlank(message = "Tên đề tài không được để trống")
    private String title;

    private String titleEn;

    private String oldTitle;

    private String oldTitleEn;

}
