package vn.fit.iuh.thesis_service.dtos.response;

import lombok.Data;
import vn.fit.iuh.thesis_service.constants.enums.DegreeLevel;
import vn.fit.iuh.thesis_service.domain.ProgramConfigVersion;
import vn.fit.iuh.thesis_service.domain.ProgramStrategy;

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
public class ProgramResponse {
    private String id;
    private DegreeLevel degreeLevel;

    private ProgramStrategy strategy;
    private ProgramConfigVersion currentVersion;
    private List<ProgramConfigVersion> versions;
}
