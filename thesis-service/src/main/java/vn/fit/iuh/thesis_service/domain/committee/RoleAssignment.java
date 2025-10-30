package vn.fit.iuh.thesis_service.domain.committee;

import lombok.*;
import org.springframework.data.mongodb.core.mapping.Field;
import vn.fit.iuh.thesis_service.constants.enums.CommitteeRole;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file RoleAssignment.java
 * @date 8/1/2025 7:24 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
public class RoleAssignment {
    @Field(name = "committee_member_id")
    private String committeeMemberId;

    private CommitteeRole role;

    
    @Field(name = "final_score")
    private Double finalScore;
}