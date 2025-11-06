package vn.fit.iuh.thesis_service.dtos.request.registration;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import vn.fit.iuh.thesis_service.constants.enums.AssignmentStatus;
import vn.fit.iuh.thesis_service.constants.enums.GuidanceMode;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file InstructorAssignmentRequest.java
 * @date 6/11/2025 2:55 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */

@Data
@NoArgsConstructor
@AllArgsConstructor
public class InstructorAssignmentCreateRequest {
    private String studentId;
    private String instructorId;
    private String registrationPeriodId;
    private GuidanceMode mode;
    private AssignmentStatus status;
}