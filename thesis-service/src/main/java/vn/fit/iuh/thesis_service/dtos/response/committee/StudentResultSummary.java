package vn.fit.iuh.thesis_service.dtos.response.committee;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import vn.fit.iuh.thesis_service.constants.enums.SessionResult;

import java.util.List;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file StudentResultSummary.java
 * @date 11/6/2025 7:30 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StudentResultSummary {
    private String studentId;
    private String personCode;
    private String fullName;
    private String classGroup;
    private String topicTitle;
    private String topicTitleEn;
    private SessionResult result;
    private Double finalScore;
    private String committeeId;
    private String committeeName;
    private List<InstructorInfo> instructors;
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class InstructorInfo {
        private String fullName;
        private List<String> degrees;
        private String mode;
    }
}

