package vn.fit.iuh.thesis_service.dtos.response.registration;

import lombok.*;
import vn.fit.iuh.thesis_service.constants.enums.AssignmentStatus;
import vn.fit.iuh.thesis_service.constants.enums.GuidanceMode;
import vn.fit.iuh.thesis_service.domain.registration.AssignmentHistory;
import vn.fit.iuh.thesis_service.dtos.response.user.StudentInfoResponse;

import java.util.List;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file StudentInstructorApprovalResponse.java
 * @date 10/24/2025 12:00 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StudentInstructorApprovalResponse {
    private String id;
    private String registrationId;
    private StudentInfoResponse student;
    private List<InstructorApprovalAssignment> instructorDetailAssignments;
    private String thesisWorkDirection;
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class InstructorApprovalAssignment {
        private InstructorBasicInfo instructor;
        private GuidanceMode mode;
        private AssignmentStatus status;
        private List<AssignmentHistory> histories;
    }
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class InstructorBasicInfo {
        private String id;
        private String fullName;
        private String email;
        private String phoneNumber;
        private String organization;
        private List<String> degrees;
        private Double masterStudentCount;
        private Double doctoralStudentCount;
        private String thesisWorkDirection;

    }
}

