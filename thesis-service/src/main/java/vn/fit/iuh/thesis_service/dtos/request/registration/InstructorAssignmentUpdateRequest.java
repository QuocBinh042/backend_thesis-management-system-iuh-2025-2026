package vn.fit.iuh.thesis_service.dtos.request.registration;

import lombok.*;
import vn.fit.iuh.thesis_service.constants.enums.AssignmentStatus;
import vn.fit.iuh.thesis_service.constants.enums.GuidanceMode;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file InstructorAssignmentUpdateRequest.java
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
public class InstructorAssignmentUpdateRequest {
    private GuidanceMode mode;
    private AssignmentStatus status;
    private String updatedBy;
    private String note;
}