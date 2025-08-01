package vn.fit.iuh.thesis_service.dtos.request.registration;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import vn.fit.iuh.thesis_service.constants.enums.AssignmentStatus;

import java.util.List;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file BulkDecideSupervisorAssignmentByIdsRequest.java
 * @date 7/4/2025 5:04 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class BulkDecideSupervisorAssignmentByIdsRequest {

    @NotEmpty(message = "Danh sách ID không được để trống")
    private List<String> ids;

    @NotNull(message = "Status không được trống")
    private AssignmentStatus status;

    @NotBlank(message = "Người thực hiện bắt buộc")
    private String actorId;

    private String note;
}
