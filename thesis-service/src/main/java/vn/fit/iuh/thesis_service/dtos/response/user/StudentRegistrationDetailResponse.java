package vn.fit.iuh.thesis_service.dtos.response.user;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import vn.fit.iuh.thesis_service.constants.enums.AssignmentStatus;

import java.time.LocalDate;
import java.util.List;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file StudentRegistrationDetailResponse.java
 * @date 10/8/2025 4:00 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StudentRegistrationDetailResponse {
    private String id;
    private String studentId;
    private String personCode;
    private String fullName;
    private String dateOfBirth;
    private String classGroup;
    private Boolean gender;
    private String email;
    
    private String registrationPeriodId;
    private String topicId;
    private String topicTitle;
    private String topicTitleEn;
    private List<InstructorAssignmentInfo> instructors;
    private LocalDate assignedDate;
    private LocalDate endedDate;
    private AssignmentStatus status;
}

