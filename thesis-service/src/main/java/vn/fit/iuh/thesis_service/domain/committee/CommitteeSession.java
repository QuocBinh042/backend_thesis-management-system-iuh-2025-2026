package vn.fit.iuh.thesis_service.domain.committee;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;
import vn.fit.iuh.thesis_service.constants.enums.SessionStatus;

import java.util.ArrayList;
import java.util.List;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file CommitteeSession.java
 * @date 8/1/2025 7:24 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Document(collection = "committee_sessions")
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
public class CommitteeSession {

    @Id
    private String id;

    @Field(name = "committee_id")
    private String committeeId;

    @Field(name = "session_number")
    private Integer sessionNumber;

    @Field(name = "schedule_info")
    private ScheduleInfo scheduleInfo;

    @Field(name = "duration_minutes")
    private Integer durationMinutes;

    @Builder.Default
    private List<SessionAttendee> attendees = new ArrayList<>();

    @Field(name = "student_results")
    @Builder.Default
    private List<String> studentResults = new ArrayList<>();

    @Field(name = "scoring_data")
    @Builder.Default
    private List<String> scoringData = new ArrayList<>();

    @Field(name = "minutes_content")
    private String minutesContent;

    private SessionStatus status;
}