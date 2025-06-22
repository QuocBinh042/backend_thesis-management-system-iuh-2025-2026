package vn.fit.iuh.thesis_service.dtos.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import vn.fit.iuh.thesis_service.constants.enums.DegreeLevel;
import vn.fit.iuh.thesis_service.constants.enums.MasterTrack;
import vn.fit.iuh.thesis_service.domain.value.CommitteeRulesByStage;
import vn.fit.iuh.thesis_service.domain.value.ReviewPolicy;
import vn.fit.iuh.thesis_service.domain.value.StageMeta;
import vn.fit.iuh.thesis_service.domain.value.SupervisorConstraint;

import java.time.Instant;
import java.time.LocalDateTime;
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
public class ProgramVersionResponse {
    private String id;
    private String programId;
    private String name;
    private String intakePeriod;
    private MasterTrack track;
    private DegreeLevel degreeLevel;

    private boolean isActive;
    private String regulationDocument;
    private CommitteeRulesByStage committeeRulesByStage;
    private SupervisorConstraint supervisorConstraint;
    private ReviewPolicy reviewPolicy;
    private Map<String, StageMeta> stageMeta;

    private Instant createdAt;
    private Instant updatedAt;
    private String createdBy;
    private String updatedBy;
} 