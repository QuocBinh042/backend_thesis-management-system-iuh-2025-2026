package vn.fit.iuh.thesis_service.dtos.response;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Field;
import vn.fit.iuh.thesis_service.domain.Auditable;

import java.time.Instant;
import java.util.List;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file RegistrationPeriodTopicCreateResponse.java
 * @date 7/6/2025 12:46 AM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class RegistrationPeriodTopicCreateResponse {
    private String id;
    private String name;
    private Instant startTime;
    private Instant endTime;
    private String facultyId;
    private List<String> programIds;
    private String description;
    private boolean active;
}
