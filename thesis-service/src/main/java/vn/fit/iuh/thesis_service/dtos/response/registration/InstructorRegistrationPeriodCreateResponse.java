package vn.fit.iuh.thesis_service.dtos.response.registration;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import vn.fit.iuh.thesis_service.constants.enums.MasterTrack;

import java.time.Instant;
import java.util.List;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file InstructorRegistrationPeriodCreateResponse.java
 * @date 6/27/2025 5:14 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class InstructorRegistrationPeriodCreateResponse {
    private String id;
    private String name;
    private String cohortId;
    private MasterTrack masterTrack;
    private String majorId;
    private Instant startDate;
    private Instant endDate;
    private String description;
    private Boolean enabled = true;
    private List<String> instructorIds;
    private Instant createdAt;
}
