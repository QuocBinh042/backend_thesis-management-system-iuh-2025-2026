package vn.fit.iuh.thesis_service.dtos.response.registration;

import lombok.*;
import vn.fit.iuh.thesis_service.constants.enums.MasterTrack;

import java.time.Instant;
import java.util.List;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file InstructorRegistrationPeriodUpdateResponse.java
 * @date 7/3/2025 3:33 AM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class InstructorRegistrationPeriodUpdateResponse {
    private String id;
    private String name;
    private String cohortId;
    private MasterTrack masterTrack;
    private String majorId;
    private Boolean enabled;
    private Instant startDate;
    private Instant endDate;
    private String description;
    private List<String> instructorIds;
    private List<String> studentIds;
    private Instant createdAt;
}
