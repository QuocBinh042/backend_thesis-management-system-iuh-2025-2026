package vn.fit.iuh.thesis_service.domain.registration;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;
import vn.fit.iuh.thesis_service.constants.enums.TopicStatus;
import vn.fit.iuh.thesis_service.domain.Auditable;

import java.time.Instant;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file TopicRegistration.java
 * @date 7/8/2025 4:00 AM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */

@Document(collection = "topic_registrations")
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Builder
public class TopicRegistration extends Auditable {
    @Id
    private String id;

    private String studentId;

    private String facultyId;

    private String title;

    private String description;

    @Field(name = "registration_period_id")
    private String registrationPeriodId;

    private TopicStatus status;

    @Field(name = "registered_at")
    private Instant registeredAt;

    @Field(name = "rejection_reason")
    private String rejectionReason;

    private Integer currentStep; // start from 2, end at 5,6,7, default is 2
}
