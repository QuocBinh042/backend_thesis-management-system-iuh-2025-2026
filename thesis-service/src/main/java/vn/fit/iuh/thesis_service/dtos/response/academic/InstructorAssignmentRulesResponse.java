package vn.fit.iuh.thesis_service.dtos.response.academic;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import vn.fit.iuh.thesis_service.constants.enums.GuidanceModeValue;
import vn.fit.iuh.thesis_service.domain.academic.GuidanceValue;
import vn.fit.iuh.thesis_service.domain.academic.InstructorAssignmentRule;

import java.util.Map;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file InstructorAssignmentRulesResponse.java
 * @date 1/15/2025 10:00 AM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InstructorAssignmentRulesResponse {
    private String programVersionId;
    private String programVersionName;
    private String degreeLevel;
    private String track;
    private InstructorAssignmentRule instructorAssignmentRule;
    private Map<GuidanceModeValue, GuidanceValue> guidanceValues;
    private InstructorConstraintResponse instructorConstraint;
}
