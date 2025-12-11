package vn.fit.iuh.thesis_service.dtos.response.committee;

import lombok.*;
import vn.fit.iuh.thesis_service.constants.enums.AcademicDegree;
import vn.fit.iuh.thesis_service.constants.enums.CommitteeRole;
import vn.fit.iuh.thesis_service.constants.enums.StageKey;

import java.util.List;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file CommitteeRulesResponse.java
 * @date 10/22/2025
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class CommitteeRulesResponse {
    private StageKey stageKey;
    private int minMemberCount;
    private int maxMemberCount;
    private List<RoleRule> roles;
    private String note;
    private String label;
    private Boolean allowInstructorAsMember;

    @Getter
    @Setter
    @AllArgsConstructor
    @NoArgsConstructor
    @Builder
    public static class RoleRule {
        private CommitteeRole role;
        private int memberCount;
        private boolean externalAllowed;
        private boolean externalRequired;
        private List<AcademicDegree> requiredDegrees;
    }
}

