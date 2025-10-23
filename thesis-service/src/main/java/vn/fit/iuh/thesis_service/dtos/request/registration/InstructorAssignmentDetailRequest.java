package vn.fit.iuh.thesis_service.dtos.request.registration;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import vn.fit.iuh.thesis_service.constants.enums.GuidanceMode;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file InstructorAssignmentDetailRequest.java
 * @date 10/23/2025
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class InstructorAssignmentDetailRequest {
    private String instructorId;
    private GuidanceMode mode;
    private Boolean isInternal;
}

