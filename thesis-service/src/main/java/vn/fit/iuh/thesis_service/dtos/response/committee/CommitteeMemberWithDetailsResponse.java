package vn.fit.iuh.thesis_service.dtos.response.committee;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import vn.fit.iuh.thesis_service.constants.enums.MemberStatus;

import java.time.LocalDateTime;
import java.util.List;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file CommitteeMemberWithDetailsResponse.java
 * @date 8/12/2025 8:42 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CommitteeMemberWithDetailsResponse {
    private String committeeMemberId;
    private String userId;
    private String fullName;
    private String organization;
    private String email;
    private String phoneNumber;
    private List<String> degrees;
    private Boolean isInternal;
    private MemberStatus status;
    private LocalDateTime invitedAt;
    private String notes;
    private List<AvailableScheduleResponse> availableSchedules;
}
