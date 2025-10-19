package vn.fit.iuh.thesis_service.dtos.response.academic;

import lombok.*;
import vn.fit.iuh.thesis_service.constants.enums.CohortStatus;
import vn.fit.iuh.thesis_service.constants.enums.DegreeLevel;
import vn.fit.iuh.thesis_service.constants.enums.MasterTrack;

import java.time.Instant;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file CohortFindByDegreeLevelResponse.java
 * @date 8/15/2025 9:07 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class CohortFindByDegreeLevelResponse {
    private String id;
    private String name;
    private CohortStatus status;
    private Integer intakeYear;
    private Integer graduationYear;
    private Integer batch;
    private DegreeLevel degreeLevel;
    private MasterTrack masterTrack;
    private Instant createdAt;
}