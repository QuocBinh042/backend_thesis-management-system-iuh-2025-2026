package vn.fit.iuh.thesis_service.dtos.request.registration;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import vn.fit.iuh.thesis_service.constants.enums.AssignmentStatus;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file StudentRegistrationRequest.java
 * @date 8/4/2025 10:53 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class StudentRegistrationCreateRequest {
    private String registrationPeriodId;
    private String studentId;
    private List<String> instructorAssignmentIds = new ArrayList<>();
    private String topicId;
    private String thesisWorkDirection;
    private LocalDate assignedDate;
    private LocalDate endedDate;
    private AssignmentStatus status;
}