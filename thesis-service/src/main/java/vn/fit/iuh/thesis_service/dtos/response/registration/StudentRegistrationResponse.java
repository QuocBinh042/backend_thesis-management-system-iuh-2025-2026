package vn.fit.iuh.thesis_service.dtos.response.registration;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import vn.fit.iuh.thesis_service.constants.enums.AssignmentStatus;
import vn.fit.iuh.thesis_service.domain.registration.AssignmentHistory;

import java.time.LocalDate;
import java.util.List;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file StudentRegistrationResponse.java
 * @date 8/4/2025 10:53 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class StudentRegistrationResponse {
    private String id;
    private String registrationPeriodId;
    private String studentId;
    private String topicId;
    private List<String> supervisorAssignmentIds;
    private LocalDate assignedDate;
    private LocalDate endedDate;
}