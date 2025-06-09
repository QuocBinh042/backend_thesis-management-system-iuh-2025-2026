package vn.fit.iuh.thesis_service.domain.value;

import lombok.Data;
import vn.fit.iuh.thesis_service.constants.enums.DegreeLevel;

import java.util.List;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file StageConfig.java
 * @date 6/4/2025 12:07 AM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Data
public class StageConfig {
    private String label;
    private String startDate;
    private String endDate;
    private boolean isRequired;
    private List<DegreeLevel> appliesTo;
}
