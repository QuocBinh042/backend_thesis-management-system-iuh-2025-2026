package vn.fit.iuh.thesis_service.domain.registration;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;
import vn.fit.iuh.thesis_service.constants.enums.AssignmentStatus;
import vn.fit.iuh.thesis_service.constants.enums.StageKey;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file StudentRegistration.java
 * @date 7/12/2025 7:20 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Document(collection = "student_registrations")
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
public class StudentRegistration{
    @Id
    private String id;

    @Field(name = "student_id")
    private String studentId;

    @Field(name = "registration_period_id")
    private String registrationPeriodId;

    @Field(name = "topic_id")
    private String topicId;

    @Field(name = "instructor_assignment_ids")
    private List<String> instructorAssignmentIds;

    @Field(name = "thesis_work_direction")
    private String thesisWorkDirection;

    @Field(name = "extension_ids")
    private List<String> extensionIds;

    @Field(name = "stage_deadlines")
    private Map<StageKey, LocalDate> stageDeadlines;

    @Field(name = "assigned_date")
    private LocalDate assignedDate;

    @Field(name = "ended_date")
    private LocalDate endedDate;

    @Field(name = "status")
    private AssignmentStatus status;

    @Field(name = "decision_id")
    private String decisionId;

}