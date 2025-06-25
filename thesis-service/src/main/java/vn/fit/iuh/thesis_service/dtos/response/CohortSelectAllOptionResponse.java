package vn.fit.iuh.thesis_service.dtos.response;

import lombok.*;
import org.springframework.data.mongodb.core.mapping.Field;
import vn.fit.iuh.thesis_service.constants.enums.CohortStatus;
import vn.fit.iuh.thesis_service.domain.value.ProgramEntry;

import java.util.List;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file CohortSelectAllOptionResponse.java
 * @date 6/21/2025 11:44 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class CohortSelectAllOptionResponse {
    private String id;

    private String name;

    private CohortStatus status;

    private Integer intakeYear;

    private Integer graduationYear;

    private List<ProgramEntry> programEntries;
}
