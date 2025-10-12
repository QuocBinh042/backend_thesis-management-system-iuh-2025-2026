package vn.fit.iuh.thesis_service.domain.registration;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;
import vn.fit.iuh.thesis_service.constants.enums.AssignmentStatus;
import vn.fit.iuh.thesis_service.constants.enums.GuidanceMode;

import java.util.List;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file InstructorAssignment.java
 * @date 6/10/2025 12:29 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Document(collection = "instructor_assignments")
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
public class InstructorAssignment {
    @Id
    private String id;

    @Field(name = "registration_period_id")
    private String registrationPeriod;

    @Field(name = "student_id")
    private String studentId;

    @Field(name = "instructor_id")
    private String instructorId;

    private GuidanceMode mode;

    private AssignmentStatus status;

    private List<AssignmentHistory> histories;

}
