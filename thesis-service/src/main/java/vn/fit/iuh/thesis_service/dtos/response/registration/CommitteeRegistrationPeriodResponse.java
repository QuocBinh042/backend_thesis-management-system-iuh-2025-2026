package vn.fit.iuh.thesis_service.dtos.response.registration;

import lombok.*;
import vn.fit.iuh.thesis_service.constants.enums.CommitteeType;
import vn.fit.iuh.thesis_service.constants.enums.DegreeLevel;
import vn.fit.iuh.thesis_service.constants.enums.MasterTrack;
import vn.fit.iuh.thesis_service.domain.Auditable;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file CommitteeRegistrationPeriodResponse.java
 * @date 9/7/2025 7:04 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Builder
public class CommitteeRegistrationPeriodResponse extends Auditable {
    private String id;

    private String name;

    private CommitteeType type;

    private DegreeLevel degreeLevel;

    private MasterTrack masterTrack;

    private String majorId;

    private Instant startDate;

    private Instant endDate;

    private String description;

    private Boolean enabled;

    private List<String> studentIds = new ArrayList<>();

}
