package vn.fit.iuh.thesis_service.dtos.request;

import jakarta.validation.constraints.NotBlank;
import lombok.*;
import org.springframework.data.mongodb.core.mapping.Field;

import java.time.Instant;
import java.util.List;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file RegistrationPeriodTopicCreateRequest.java
 * @date 7/6/2025 12:43 AM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class RegistrationPeriodTopicCreateRequest {
    @NotBlank(message = "Tên đăng ký không được để trống")
    private String name;
    private Instant startTime;
    private Instant endTime;
    private String facultyId;
    private List<String> programIds;
    @NotBlank(message = "Mô tả không được để trống")
    private String description;
}
