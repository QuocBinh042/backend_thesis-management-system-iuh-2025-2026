package vn.fit.iuh.thesis_service.domain.committee;

import lombok.*;
import org.springframework.data.mongodb.core.mapping.Field;
import vn.fit.iuh.thesis_service.constants.enums.CommitteeRole;
import vn.fit.iuh.thesis_service.constants.enums.MemberStatus;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file CommitteeMember.java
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
public class CommitteeMember {

    @Field(name = "member_id")
    private String memberId;

    @Builder.Default
    @Field(name = "available_roles")
    private List<CommitteeRole> availableRoles = new ArrayList<>();

    private MemberStatus status;

    @Field(name = "invited_at")
    private LocalDateTime invitedAt;

    @Field(name = "confirmed_at")
    private LocalDateTime confirmedAt;

    @Field(name = "replacement_reason")
    private String replacementReason;

    @Field(name = "replaced_by")
    private String replacedBy;

    private String notes;
}