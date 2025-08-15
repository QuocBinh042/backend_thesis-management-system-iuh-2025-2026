package vn.fit.iuh.thesis_service.dtos.request.academic;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import vn.fit.iuh.thesis_service.constants.enums.CohortStatus;
import vn.fit.iuh.thesis_service.domain.academic.StageTiming;

import java.util.Map;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file CohortRequest.java
 * @date 6/8/2025 5:01 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CohortRequest {
    private String name;
    private Integer intakeYear;
    private Integer graduationYear;
    private CohortStatus status;
    private String programVersionId;
    private Map<String, StageTiming> stageTimings;
} 