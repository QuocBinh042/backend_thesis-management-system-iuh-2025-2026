package vn.fit.iuh.thesis_service.dtos.request.committee;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import vn.fit.iuh.thesis_service.constants.enums.SessionResult;
import vn.fit.iuh.thesis_service.constants.enums.SessionStatus;
import vn.fit.iuh.thesis_service.domain.committee.RoleAssignment;

import java.util.List;
/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file CommitteeSessionUpdateRequest.java
 * @date 8/12/2025 9:50 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CommitteeSessionUpdateRequest {

    private String studentId;

    private String committeeId;

    private List<RoleAssignment> roleAssignments;

    private String scheduleInfoId;

    @NotNull(message = "Status is required")
    private SessionStatus status;

    private Double finalScore;

    private SessionResult finalResult;
}