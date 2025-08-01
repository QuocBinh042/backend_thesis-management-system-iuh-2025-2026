package vn.fit.iuh.thesis_service.dtos.request.registration;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import vn.fit.iuh.thesis_service.constants.enums.AssignmentStatus;
import vn.fit.iuh.thesis_service.constants.enums.GuidanceMode;

import java.time.LocalDate;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file SupervisorAssignmentUpdateRequest.java
 * @date 7/4/2025 4:11 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class SupervisorAssignmentUpdateRequest {

    @NotNull(message = "Guidance mode is required")
    private GuidanceMode mode;

    @NotNull(message = "Assignment status is required")
    private AssignmentStatus status;

    private LocalDate endedDate;      // Có thể null nếu chưa kết thúc

    @NotBlank(message = "Actor ID (updatedBy) is required")
    private String updatedBy;         // Người thực hiện cập nhật (để ghi vào history)

    private String note;              // Ghi chú (optional)
}