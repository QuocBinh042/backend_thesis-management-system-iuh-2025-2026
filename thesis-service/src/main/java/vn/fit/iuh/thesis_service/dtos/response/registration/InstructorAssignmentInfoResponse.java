package vn.fit.iuh.thesis_service.dtos.response.registration;

import lombok.*;
import vn.fit.iuh.thesis_service.constants.enums.AssignmentStatus;
import vn.fit.iuh.thesis_service.constants.enums.GuidanceMode;
import vn.fit.iuh.thesis_service.domain.registration.AssignmentHistory;
import vn.fit.iuh.thesis_service.dtos.response.user.InstructorInfoResponse;
import vn.fit.iuh.thesis_service.dtos.response.user.StudentInfoResponse;

import java.util.List;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file InstructorAssignmentInfoResponse.java
 * @date 7/1/2025 11:31 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class InstructorAssignmentInfoResponse {
    private String id;
    private StudentInfoResponse student;
    private InstructorInfoResponse instructor;
    private GuidanceMode mode;
    private AssignmentStatus status;
    private List<AssignmentHistory> histories;

}

