package vn.fit.iuh.thesis_service.dtos.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import vn.fit.iuh.thesis_service.constants.enums.DegreeLevel;
import vn.fit.iuh.thesis_service.constants.enums.MasterTrack;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.List;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file ProgramResponse.java
 * @date 6/4/2025 12:48 AM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProgramResponse {
    private String id;
    private DegreeLevel degreeLevel;
    private MasterTrack track;
    private String name;
    private String description;
    private List<String> versionIds;
    private Instant createdAt;
    private Instant updatedAt;
    private String createdBy;
    private String updatedBy;
}
