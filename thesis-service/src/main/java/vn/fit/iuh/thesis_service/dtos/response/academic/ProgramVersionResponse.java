package vn.fit.iuh.thesis_service.dtos.response.academic;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import vn.fit.iuh.thesis_service.constants.enums.DegreeLevel;
import vn.fit.iuh.thesis_service.constants.enums.MasterTrack;
import vn.fit.iuh.thesis_service.domain.committee.CommitteeRules;
import vn.fit.iuh.thesis_service.domain.academic.ReviewPolicy;
import vn.fit.iuh.thesis_service.domain.academic.StageMeta;
import vn.fit.iuh.thesis_service.domain.academic.InstructorAssignmentRule;
import vn.fit.iuh.thesis_service.domain.academic.InstructorConstraint;
import vn.fit.iuh.thesis_service.domain.academic.GuidanceValue;
import vn.fit.iuh.thesis_service.constants.enums.GuidanceModeValue;

import java.time.Instant;
import java.util.List;
import java.util.Map;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file ProgramVersionResponse.java
 * @date 6/8/2025 5:01 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProgramVersionResponse{
    private String id;
    private String name;
    private String programName;
    private DegreeLevel degreeLevel;
    private MasterTrack track;
    private boolean active;
    private String regulationDocument;
    private Instant createdAt;
    private List<StageMeta> stageMeta;
    private List<CommitteeRules> committeeRules;
    private InstructorConstraint instructorConstraint;
    private InstructorAssignmentRule instructorAssignmentRule;
    private ReviewPolicy reviewPolicy;
    private Map<GuidanceModeValue, GuidanceValue> guidanceValues;


} 