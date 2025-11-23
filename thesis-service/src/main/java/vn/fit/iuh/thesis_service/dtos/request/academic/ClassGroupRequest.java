package vn.fit.iuh.thesis_service.dtos.request.academic;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import vn.fit.iuh.thesis_service.constants.enums.MasterTrack;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file ClassGroupRequest.java
 * @date 6/11/2025 2:55 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ClassGroupRequest {
    @NotBlank(message = "Class code is required")
    private String code;

    @NotBlank(message = "Class name is required")
    private String name;

    @NotBlank(message = "Cohort ID is required")
    private String cohortId;

    @NotBlank(message = "Major ID is required")
    private String majorId;

    @NotNull(message = "Active status is required")
    private Boolean active;

    private MasterTrack masterTrack;
} 