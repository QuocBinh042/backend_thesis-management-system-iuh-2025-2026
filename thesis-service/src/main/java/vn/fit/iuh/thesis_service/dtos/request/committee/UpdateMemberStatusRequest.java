package vn.fit.iuh.thesis_service.dtos.request.committee;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import vn.fit.iuh.thesis_service.constants.enums.MemberStatus;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file UpdateMemberStatusRequest.java
 * @date 8/12/2025 8:41 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UpdateMemberStatusRequest {

    private String memberId;

    private MemberStatus status;

    private String notes;

    private String replacementReason;

    private String replacedBy;
}