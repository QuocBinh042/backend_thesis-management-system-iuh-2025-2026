package vn.fit.iuh.thesis_service.dtos.response.registration;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import vn.fit.iuh.thesis_service.constants.enums.AssignmentStatus;
import vn.fit.iuh.thesis_service.constants.enums.GuidanceMode;
import vn.fit.iuh.thesis_service.domain.registration.AssignmentHistory;

import java.util.List;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file InstructorAssignmentResponse.java
 * @date 6/11/2025 2:57 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */

@Data
@NoArgsConstructor
@AllArgsConstructor
public class InstructorAssignmentResponse {
    private String id;
    private String studentId;
    private String instructorId;
    private GuidanceMode mode;
    private AssignmentStatus status;
    private List<AssignmentHistory> histories;
}