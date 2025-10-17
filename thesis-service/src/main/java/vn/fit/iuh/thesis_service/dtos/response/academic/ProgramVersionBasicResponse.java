package vn.fit.iuh.thesis_service.dtos.response.academic;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import vn.fit.iuh.thesis_service.constants.enums.DegreeLevel;
import vn.fit.iuh.thesis_service.constants.enums.MasterTrack;

import java.time.Instant;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file ProgramVersionBasicResponse.java
 * @date 1/15/2025 2:30 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProgramVersionBasicResponse {
    private String id;
    private String name;
    private String programName;
    private MasterTrack track;
    private DegreeLevel degreeLevel;
    private boolean active;
    private String regulationDocument;
    private Instant createdAt;
}
