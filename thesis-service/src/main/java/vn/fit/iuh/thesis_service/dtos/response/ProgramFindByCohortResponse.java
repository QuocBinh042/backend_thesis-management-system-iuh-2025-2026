package vn.fit.iuh.thesis_service.dtos.response;

import lombok.*;
import org.springframework.data.mongodb.core.mapping.Field;
import vn.fit.iuh.thesis_service.constants.enums.DegreeLevel;
import vn.fit.iuh.thesis_service.constants.enums.MasterTrack;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file ProgramFindByCohortResponse.java
 * @date 6/18/2025 4:49 AM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ProgramFindByCohortResponse {
    private String id;

    private DegreeLevel degreeLevel;

    private MasterTrack track;

    private String name;
    private Integer intakeYear;

    private Integer graduationYear;
}
