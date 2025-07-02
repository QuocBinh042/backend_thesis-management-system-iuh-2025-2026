package vn.fit.iuh.thesis_service.dtos.response;

import lombok.*;
import lombok.experimental.SuperBuilder;
import org.springframework.data.annotation.Id;
import vn.fit.iuh.thesis_service.domain.Auditable;
import vn.fit.iuh.thesis_service.domain.InstructorRegistrationPeriod;

import java.time.Instant;
import java.util.List;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file InstructorRegistrationPeriodResponse.java
 * @date 6/27/2025 9:19 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class InstructorRegistrationPeriodResponse {
    private String id;
    private String registrationName;
    private Instant startDate;
    private Instant endDate;
    private String description;
    private String facultyId;
    private List<String> programIds;
    private List<String> instructorIds;
    private String facultyId;
    private String facultyName;
    private String facultyCode;
    private boolean enabled = true;
    private Instant createdAt;
    private Instant updatedAt;
    private String createdBy;
    private String updatedBy;
}
