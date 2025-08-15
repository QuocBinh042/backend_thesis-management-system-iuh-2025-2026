package vn.fit.iuh.thesis_service.dtos.response.academic;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import vn.fit.iuh.thesis_service.constants.enums.MilestoneStatus;

import java.time.LocalDate;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file StageTimingResponse.java
 * @date 6/22/2025 2:12 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class StageTimingResponse {
    private String label;
    private LocalDate startDate;
    private LocalDate endDate;
    private MilestoneStatus status;
    private String note;
}
