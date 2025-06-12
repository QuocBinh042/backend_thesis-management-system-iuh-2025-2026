package vn.fit.iuh.thesis_service.dtos.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file DepartmentStaffRequest.java
 * @date 6/11/2025 2:55 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DepartmentStaffRequest {
    @NotBlank(message = "User ID is required")
    private String userId;

    @NotBlank(message = "Department ID is required")
    private String departmentId;

    @NotBlank(message = "Department name is required")
    private String departmentName;

    @NotNull(message = "Active status is required")
    private Boolean isActive;
} 