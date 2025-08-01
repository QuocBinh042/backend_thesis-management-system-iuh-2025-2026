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
 * @file RegistrationPeriodTopic.java
 * @date 7/6/2025 12:24 AM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */

@Document(collection = "registration_period_topics")
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Builder
public class RegistrationPeriodTopic extends Auditable {
    @Id
    private String id;
    private String name;
    @Field(name = "start_time")
    private Instant startTime;
    @Field(name = "end_time")
    private Instant endTime;
    private String facultyId;
    private List<String> programIds;
    private String description;
    private boolean active = true;
}
