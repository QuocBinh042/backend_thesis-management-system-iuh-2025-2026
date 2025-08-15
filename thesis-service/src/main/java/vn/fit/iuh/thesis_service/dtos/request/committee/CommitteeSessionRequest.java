package vn.fit.iuh.thesis_service.dtos.request.committee;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import vn.fit.iuh.thesis_service.constants.enums.SessionStatus;
import vn.fit.iuh.thesis_service.domain.committee.ScheduleInfo;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file CommitteeSessionRequest.java
 * @date 8/1/2025 9:26 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CommitteeSessionRequest {

    @NotBlank(message = "Committee ID is required")
    private String committeeId;

    @NotNull(message = "Session number is required")
    private Integer sessionNumber;

    @NotNull(message = "Schedule info is required")
    private ScheduleInfo scheduleInfo;

    private Integer durationMinutes;

    private String minutesContent;

    @NotNull(message = "Status is required")
    private SessionStatus status;
}
