package vn.fit.iuh.thesis_service.dtos.response.committee;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import vn.fit.iuh.thesis_service.constants.enums.CommitteeRole;
import vn.fit.iuh.thesis_service.constants.enums.MemberStatus;

import java.time.LocalDateTime;
import java.util.List;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file CommitteeMemberResponse.java
 * @date 8/12/2025 8:42 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class CommitteeMemberResponse {

    private String memberId;
    private List<CommitteeRole> availableRoles;
    private MemberStatus status;
    private LocalDateTime invitedAt;
    private LocalDateTime confirmedAt;
    private String replacementReason;
    private String replacedBy;
    private String notes;
}