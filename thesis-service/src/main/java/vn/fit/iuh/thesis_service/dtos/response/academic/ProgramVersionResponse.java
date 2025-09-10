package vn.fit.iuh.thesis_service.dtos.response.academic;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import vn.fit.iuh.thesis_service.constants.enums.DegreeLevel;
import vn.fit.iuh.thesis_service.constants.enums.MasterTrack;
import vn.fit.iuh.thesis_service.domain.Auditable;
import vn.fit.iuh.thesis_service.domain.committee.CommitteeRulesByStage;
import vn.fit.iuh.thesis_service.domain.academic.ReviewPolicy;
import vn.fit.iuh.thesis_service.domain.academic.StageMeta;
import vn.fit.iuh.thesis_service.domain.academic.SupervisorAssignmentRule;
import vn.fit.iuh.thesis_service.domain.academic.SupervisorConstraint;

import java.time.Instant;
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
    private String programId;
    private String name;
    private MasterTrack track;
    private DegreeLevel degreeLevel;

    private boolean active;
    private String regulationDocument;
    private CommitteeRulesByStage committeeRulesByStage;
    private SupervisorConstraint supervisorConstraint;
    private SupervisorAssignmentRule supervisorAssignmentRule;
    private ReviewPolicy reviewPolicy;
    private Map<String, StageMeta> stageMeta;

    private Instant createdAt;
    private String updatedBy;
    private String createdBy;

    private Instant updatedAt;

} 