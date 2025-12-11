package vn.fit.iuh.thesis_service.domain.committee;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import vn.fit.iuh.thesis_service.constants.enums.StageKey;
import org.springframework.data.mongodb.core.mapping.Field;
import java.util.List;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file CommitteeRules.java
 * @date 6/4/2025 12:08 AM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City
 *            (IUH). All rights reserved.
 * @since 1.0
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class CommitteeRules {
    @Field(name = "stage_key")
    private StageKey stageKey;
    @Field(name = "min_member_count")
    private int minMemberCount;
    @Field(name = "max_member_count")
    private int maxMemberCount;
    @Field(name = "roles")
    private List<CommitteeRoleRule> roles;
    private String note;
    private String label;
    @Field(name = "allow_instructor_as_member")
    private Boolean allowInstructorAsMember;
}
