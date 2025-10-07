package vn.fit.iuh.thesis_service.dtos.request.committee;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import vn.fit.iuh.thesis_service.constants.enums.SessionStatus;
import vn.fit.iuh.thesis_service.domain.committee.ScheduleInfo;
import vn.fit.iuh.thesis_service.domain.committee.SessionAttendee;

import java.util.List;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file CommitteeSessionCreateRequest.java
 * @date 8/12/2025 9:50 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CommitteeSessionCreateRequest {

    @NotBlank(message = "Committee ID is required")
    private String committeeId;

    @NotNull(message = "Session number is required")
    private Integer sessionNumber;

    private ScheduleInfo scheduleInfo;

    private Integer durationMinutes;

    private List<SessionAttendee> attendees;

    private List<String> studentResults;

    private List<String> scoringData;

    private String minutesContent;

    @NotNull(message = "Status is required")
    private SessionStatus status;
}
