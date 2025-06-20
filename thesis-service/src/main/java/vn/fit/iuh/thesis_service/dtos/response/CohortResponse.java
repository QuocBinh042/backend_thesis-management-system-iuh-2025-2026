package vn.fit.iuh.thesis_service.dtos.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import vn.fit.iuh.thesis_service.constants.enums.CohortStatus;
import vn.fit.iuh.thesis_service.domain.value.MilestoneConfig;
import vn.fit.iuh.thesis_service.dtos.ProgramEntryDto;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.List;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file CohortResponse.java
 * @date 6/8/2025 5:01 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CohortResponse {
    private String id;
    private String name;
    private Integer intakeYear;
    private Integer graduationYear;
    private CohortStatus status;

    private List<ProgramEntryDto> programEntries;

    private Instant createdAt;
    private Instant updatedAt;
    private String createdBy;
    private String updatedBy;
} 