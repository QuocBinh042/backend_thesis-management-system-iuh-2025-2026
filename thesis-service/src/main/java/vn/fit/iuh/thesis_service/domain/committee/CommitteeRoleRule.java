package vn.fit.iuh.thesis_service.domain.committee;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.mongodb.core.mapping.Field;
import vn.fit.iuh.thesis_service.constants.enums.AcademicDegree;
import vn.fit.iuh.thesis_service.constants.enums.CommitteeRole;

import java.util.List;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file CommitteeRoleRule.java
 * @date 6/4/2025 12:08 AM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CommitteeRoleRule {
    @Field(name = "role")
    private CommitteeRole role;
    @Field(name = "member_count")
    private int memberCount;
    @Field(name = "external_allowed")
    private boolean externalAllowed;
    @Field(name = "external_required")
    private boolean externalRequired;
    @Field(name = "required_degrees")
    private List<AcademicDegree> requiredDegrees;
}
