package vn.fit.iuh.thesis_service.dtos.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import vn.fit.iuh.thesis_service.constants.enums.AssignmentStatus;
import vn.fit.iuh.thesis_service.constants.enums.GuidanceMode;
import vn.fit.iuh.thesis_service.constants.enums.StageKey;

import java.time.LocalDate;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file SupervisorAssignmentRequest.java
 * @date 6/11/2025 2:55 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SupervisorAssignmentRequest {
    @NotNull(message = "Milestone stage key is required")
    private StageKey milestoneStageKey;

    @NotBlank(message = "Student ID is required")
    private String studentId;

    @NotBlank(message = "Supervisor ID is required")
    private String supervisorId;

    @NotNull(message = "Guidance mode is required")
    private GuidanceMode mode;

    private AssignmentStatus status;

    private LocalDate assignedDate;
    private LocalDate endedDate;
} 