package vn.fit.iuh.thesis_service.dtos.request.academic;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import vn.fit.iuh.thesis_service.constants.enums.DegreeLevel;
import vn.fit.iuh.thesis_service.constants.enums.MasterTrack;
import vn.fit.iuh.thesis_service.domain.committee.CommitteeRules;
import vn.fit.iuh.thesis_service.domain.academic.ReviewPolicy;
import vn.fit.iuh.thesis_service.domain.academic.GuidanceValue;
import vn.fit.iuh.thesis_service.domain.academic.StageMeta;
import vn.fit.iuh.thesis_service.domain.academic.InstructorAssignmentRule;
import vn.fit.iuh.thesis_service.constants.enums.GuidanceModeValue;

import java.util.List;
import java.util.Map;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file ProgramVersionRequest.java
 * @date 6/8/2025 5:01 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProgramVersionRequest {
    private String name;
    private String programName;
    private MasterTrack track;
    private DegreeLevel degreeLevel;
    private boolean active;
    private String regulationDocument;
    private List<CommitteeRules> committeeRules;
    private String instructorConstraintId;
    private InstructorAssignmentRule instructorAssignmentRule;
    private ReviewPolicy reviewPolicy;
    private List<StageMeta> stageMeta;
    private Map<GuidanceModeValue, GuidanceValue> guidanceValues;
} 