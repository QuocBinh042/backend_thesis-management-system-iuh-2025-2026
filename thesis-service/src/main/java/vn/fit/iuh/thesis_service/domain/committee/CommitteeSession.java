package vn.fit.iuh.thesis_service.domain.committee;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;
import vn.fit.iuh.thesis_service.constants.enums.SessionResult;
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
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
@Document(collection = "committee_sessions")
public class CommitteeSession {
    @Id
    private String id;

    @Field(name = "committee_id")
    private String committeeId;

    @Field(name = "student_id")
    private String studentId;

    private List<RoleAssignment> roleAssignment = new ArrayList<>();

    private ScheduleInfo scheduleInfo;

    private SessionStatus status;

    @Field(name = "final_score")
    private Double finalScore;

    @Field(name = "final_result")
    private SessionResult finalResult;
}