package vn.fit.iuh.thesis_service.domain;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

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
public class InstructorRegistrationPeriod extends Auditable {
    @Id
    private String id;
    private String registrationName;
    private Instant startDate;
    private Instant endDate;
    private String description;
    private String facultyId;
    private List<String> programIds;
    private List<String> instructorIds;
    private String facultyId;
    private boolean enabled = true;
}
