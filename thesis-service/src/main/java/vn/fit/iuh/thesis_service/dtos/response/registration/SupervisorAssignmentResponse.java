package vn.fit.iuh.thesis_service.dtos.response.registration;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import vn.fit.iuh.thesis_service.constants.enums.AssignmentStatus;
import vn.fit.iuh.thesis_service.constants.enums.GuidanceMode;
import vn.fit.iuh.thesis_service.domain.registration.AssignmentHistory;

import java.time.LocalDate;
import java.util.List;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file SupervisorAssignmentResponse.java
 * @date 6/11/2025 2:57 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SupervisorAssignmentResponse {
    private String id;
    private String registrationPeriod;
    private String studentId;
    private String supervisorId;
    private GuidanceMode mode;
    private AssignmentStatus status;
    private LocalDate assignedDate;
    private LocalDate endedDate;
    private List<AssignmentHistory> histories;
}