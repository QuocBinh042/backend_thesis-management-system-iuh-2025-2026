package vn.fit.iuh.thesis_service.dtos.response.registration;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import vn.fit.iuh.thesis_service.constants.enums.AssignmentStatus;
import vn.fit.iuh.thesis_service.constants.enums.GuidanceMode;
import vn.fit.iuh.thesis_service.domain.registration.AssignmentHistory;
import vn.fit.iuh.thesis_service.dtos.response.user.InstructorInfoResponse;

import java.util.List;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file InstructorAssignmentDetailResponse.java
 * @date 10/7/2025 12:58 AM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class InstructorDetailAssignmentResponse {
    private InstructorInfoResponse instructor;
    private GuidanceMode mode;
    private AssignmentStatus status;
    private List<AssignmentHistory> histories;
}
