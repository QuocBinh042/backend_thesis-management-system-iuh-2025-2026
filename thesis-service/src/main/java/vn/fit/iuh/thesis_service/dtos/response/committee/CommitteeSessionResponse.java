package vn.fit.iuh.thesis_service.dtos.response.committee;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import vn.fit.iuh.thesis_service.constants.enums.SessionStatus;
import vn.fit.iuh.thesis_service.domain.committee.ScheduleInfo;
import vn.fit.iuh.thesis_service.domain.committee.SessionAttendee;

import java.util.List;
/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file CommitteeSessionResponse.java
 * @date 8/1/2025 9:25 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class CommitteeSessionResponse {

    private String id;
    private String committeeId;
    private Integer sessionNumber;
    private ScheduleInfo scheduleInfo;
    private Integer durationMinutes;
    private List<SessionAttendee> attendees;
    private List<String> studentResults;
    private List<String> scoringData;
    private String minutesContent;
    private SessionStatus status;
}
