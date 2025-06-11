package vn.fit.iuh.thesis_service.dtos.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import vn.fit.iuh.thesis_service.constants.enums.AcademicDegree;
import java.util.List;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file SupervisorRequest.java
 * @date 6/11/2025 2:55 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class SupervisorRequest {
    @NotBlank(message = "User ID is required")
    private String userId;

    @NotNull(message = "Academic degree is required")
    private AcademicDegree degree;

    @NotNull(message = "Internal status is required")
    private Boolean isInternal;

    @NotNull(message = "Approval status is required")
    private Boolean isApproved;

    private Integer currentStudentCount;
    private List<String> currentStudentIds;
} 