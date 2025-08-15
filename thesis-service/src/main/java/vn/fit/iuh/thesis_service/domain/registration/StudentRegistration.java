package vn.fit.iuh.thesis_service.domain.registration;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;
import vn.fit.iuh.thesis_service.constants.enums.AssignmentStatus;
import vn.fit.iuh.thesis_service.constants.enums.RegistrationStatus;
import vn.fit.iuh.thesis_service.domain.Auditable;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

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
public class StudentRegistration extends Auditable {
    @Id
    private String id;

    @Field(name = "student_id")
    private String studentId;

    @Field(name = "registration_period_id")
    private String registrationPeriodId;

    @Field(name = "topic_id")
    private String topicId;

    @Field(name = "supervisor_assignment_ids")
    private List<String> supervisorAssignmentIds  = new ArrayList<>();

    @Field(name = "assigned_date")
    private LocalDate assignedDate;

    @Field(name = "ended_date")
    private LocalDate endedDate;

    @Field(name = "status")
    private RegistrationStatus registrationStatus;

}