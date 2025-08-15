package vn.fit.iuh.thesis_service.dtos.request.academic;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import vn.fit.iuh.thesis_service.constants.enums.DegreeLevel;
import vn.fit.iuh.thesis_service.constants.enums.MasterTrack;

import java.util.List;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file ProgramRequest.java
 * @date 6/4/2025 12:47 AM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProgramRequest {
    private DegreeLevel degreeLevel;
    private MasterTrack track;
    private String name;
    private String description;
    private boolean isActive;
    private List<String> versionIds;
}
