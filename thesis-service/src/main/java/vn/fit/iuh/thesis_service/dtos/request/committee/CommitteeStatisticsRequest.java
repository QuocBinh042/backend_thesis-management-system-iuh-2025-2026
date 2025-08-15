package vn.fit.iuh.thesis_service.dtos.request.committee;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import vn.fit.iuh.thesis_service.constants.enums.CommitteeType;
import vn.fit.iuh.thesis_service.constants.enums.DegreeLevel;
/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file CommitteeStatisticsRequest.java
 * @date 8/13/2025 8:13 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CommitteeStatisticsRequest {
    private String facultyId;
    private String period;
    private DegreeLevel degreeLevel;
    private CommitteeType type;
}