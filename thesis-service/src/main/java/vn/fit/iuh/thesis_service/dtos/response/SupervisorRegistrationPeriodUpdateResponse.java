package vn.fit.iuh.thesis_service.dtos.response;

import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.time.Instant;
import java.util.List;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file SupervisorRegistrationPeriodUpdateResponse.java
 * @date 7/3/2025 3:33 AM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class SupervisorRegistrationPeriodUpdateResponse {
    private String id;
    private String registrationName;
    private boolean enabled;
    private Instant startDate;
    private Instant endDate;
    private String description;
    private List<String> programIds;
} 