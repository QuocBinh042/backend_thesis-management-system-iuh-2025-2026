package vn.fit.iuh.thesis_service.dtos.request.committee;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file AddMembersToCommitteeRequest.java
 * @date 8/12/2025 8:41 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AddMembersToCommitteeRequest {
    @NotEmpty(message = "Members list cannot be empty")
    private List<CommitteeMemberRequest> members;
}