package vn.fit.iuh.thesis_service.dtos.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.*;
import org.springframework.data.mongodb.core.mapping.Field;
import vn.fit.iuh.thesis_service.constants.enums.DegreeLevel;
import vn.fit.iuh.thesis_service.constants.enums.MasterTrack;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file ProgramSelectAllResponse.java
 * @date 6/19/2025 12:22 AM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ProgramSelectAllResponse {
    private String id;

    private DegreeLevel degreeLevel;

    private MasterTrack track;

    private String name;

    private String description;
    
    private String cohortId;
}
