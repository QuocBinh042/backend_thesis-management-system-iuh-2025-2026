package vn.fit.iuh.thesis_service.domain.registration;

import lombok.*;

import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;
import vn.fit.iuh.thesis_service.constants.enums.MasterTrack;

import java.time.Instant;
import java.util.List;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file InstructorRegistrationPeriod.java
 * @date 6/27/2025 4:21 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */

@Document(collection = "instructor_registration_periods")
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Builder
public class InstructorRegistrationPeriod {
    @Id
    private String id;

    private String name;

    @Field(name = "cohort_id")
    private String cohortId;

    @Field(name = "track")
    private MasterTrack masterTrack;

    @Field(name = "major_id")
    private String majorId;

    @Field(name = "start_date")
    private Instant startDate;

    @Field(name = "end_date")
    private Instant endDate;

    private String description;

    @Field(name = "instructor_ids")
    private List<String> instructorIds;
    
    @Field(name = "student_ids")
    private List<String> studentIds;
    
    private Boolean enabled;

    @CreatedDate
    @Field(name = "created_at")
    private Instant createdAt;

} 