package vn.fit.iuh.thesis_service.dtos.response.registration;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import vn.fit.iuh.thesis_service.constants.enums.AssignmentStatus;
import vn.fit.iuh.thesis_service.domain.registration.ApprovalHistory;

import java.util.List;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file StudentApprovalDetailResponse.java
 * @date 10/24/2025 12:00 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StudentApprovalDetailResponse {
    private String id;
    private String studentId;
    private String personCode;
    private String fullName;
    private String dateOfBirth;
    private String classGroup;
    private Boolean gender;
    private String email;
    
    private String topicTitle;
    private String topicTitleEn;
    
    private List<InstructorBasicInfo> instructors;
    
    private String approvalId;
    private AssignmentStatus approvalStatus;
    private List<ApprovalHistory> approvalHistory;
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class InstructorBasicInfo {
        private String instructorName;
        private List<String> degrees;
        private String mode;
    }
}

