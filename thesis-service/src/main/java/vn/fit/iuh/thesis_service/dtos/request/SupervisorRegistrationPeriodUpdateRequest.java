package vn.fit.iuh.thesis_service.dtos.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.time.Instant;
import java.util.List;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file SupervisorRegistrationPeriodUpdateRequest.java
 * @date 7/3/2025 3:31 AM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class SupervisorRegistrationPeriodUpdateRequest {
    @NotBlank(message = "ID không được để trống")
    private String id;
    @NotBlank(message = "Tên đăng ký không được để trống")
    private String registrationName;
    private boolean enabled;
    private Instant startDate;
    private Instant endDate;
    @NotBlank(message = "Mô tả không được để trống")
    private String description;
    private List<String> programIds;
} 