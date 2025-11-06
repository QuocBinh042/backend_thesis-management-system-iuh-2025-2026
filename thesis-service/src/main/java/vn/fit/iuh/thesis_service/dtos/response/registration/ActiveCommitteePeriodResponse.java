package vn.fit.iuh.thesis_service.dtos.response.registration;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import vn.fit.iuh.thesis_service.constants.enums.AssignmentStatus;

import java.time.Instant;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file ActiveCommitteePeriodResponse.java
 * @date 11/5/2025 12:00 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ActiveCommitteePeriodResponse {
    private String periodId;
    private String periodName;
    private Instant startDate;
    private Instant endDate;
    private String description;
    private AssignmentStatus approvalStatus;
}

