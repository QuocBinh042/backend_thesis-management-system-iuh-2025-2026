package vn.fit.iuh.thesis_service.dtos.response.registration;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.util.List;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file SupervisorRegistrationPeriodCreateResponse.java
 * @date 6/27/2025 5:14 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class SupervisorRegistrationPeriodCreateResponse {
    private String id;
    private String registrationName;
    private Instant startDate;
    private Instant endDate;
    private String description;
    private String facultyId;
    private List<String> programIds;
    private boolean enabled;
    private List<String> instructorIds;
} 