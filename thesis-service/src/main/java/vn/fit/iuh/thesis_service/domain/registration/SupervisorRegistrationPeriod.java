package vn.fit.iuh.thesis_service.domain.registration;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;
import vn.fit.iuh.thesis_service.domain.Auditable;

import java.time.Instant;
import java.util.List;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file SupervisorRegistrationPeriod.java
 * @date 6/27/2025 4:21 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */

@Document(collection = "supervisor_registration_periods")
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Builder
public class SupervisorRegistrationPeriod extends Auditable {
    @Id
    private String id;
    @Field(name = "registration_name")
    private String registrationName;
    @Field(name = "start_date")
    private Instant startDate;
    @Field(name = "end_date")
    private Instant endDate;
    private String description;
    @Field(name = "faculty_id")
    private String facultyId;
    @Field(name = "cohort_ids")
    private List<String> cohortIds;
    @Field(name = "program_ids")
    private List<String> programIds;
    @Field(name = "instructor_ids")
    private List<String> instructorIds;
    private boolean enabled = true;
} 