package vn.fit.iuh.thesis_service.domain;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;
import vn.fit.iuh.thesis_service.constants.enums.AssignmentStatus;
import vn.fit.iuh.thesis_service.constants.enums.GuidanceMode;
import vn.fit.iuh.thesis_service.domain.value.AssignmentHistory;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file SupervisorAssignment.java
 * @date 6/10/2025 12:29 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Document(collection = "supervisor_assignments")
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
public class SupervisorAssignment extends Auditable {
    @Id
    private String id;

    @Field(name = "registration_period_id")
    private String registrationPeriod;

    @Field(name = "student_id")
    private String studentId;

    @Field(name = "supervisor_id")
    private String supervisorId;

    private GuidanceMode mode;

    private AssignmentStatus status;

    @Field(name = "assigned_date")
    private LocalDate assignedDate;

    @Field(name = "ended_date")
    private LocalDate endedDate;

    private List<AssignmentHistory> history = new ArrayList<>();

}
