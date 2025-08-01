package vn.fit.iuh.thesis_service.domain.committee;

import lombok.*;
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

//    private User member;

    @Builder.Default
    private List<CommitteeRole> availableRoles = new ArrayList<>();

    private MemberStatus status;

    private LocalDateTime invitedAt;

    private LocalDateTime confirmedAt;

    private String replacementReason;

    private String replacedBy;

    private String notes;
}