package vn.fit.iuh.thesis_service.dtos.request.registration;

import lombok.*;
import vn.fit.iuh.thesis_service.constants.enums.CommitteeType;
import vn.fit.iuh.thesis_service.constants.enums.DegreeLevel;
import vn.fit.iuh.thesis_service.constants.enums.MasterTrack;

import java.time.Instant;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file CommitteeRegistrationPeriodCreateRequest.java
 * @date 9/7/2025 5:27 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Builder
public class CommitteeRegistrationPeriodCreateRequest {
    private String name;

    private CommitteeType type;

    private DegreeLevel degreeLevel;

    private MasterTrack masterTrack;

    private String majorId;

    private String cohortId;

    private Instant startDate;

    private Instant endDate;

    private String description;

    private Boolean enabled;
}
