package vn.fit.iuh.thesis_service.dtos.response;

import lombok.*;
import vn.fit.iuh.thesis_service.constants.enums.ActionType;
import vn.fit.iuh.thesis_service.constants.enums.AssignmentStatus;
import vn.fit.iuh.thesis_service.constants.enums.GuidanceMode;

import java.time.LocalDate;
import java.util.List;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file SupervisorAssignmentInfoResponse.java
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
public class SupervisorAssignmentInfoResponse {
    private String assignmentId;
    private String studentId;
    private String supervisorId;
    private StudentInfo student;
    private InstructorInfo supervisor;
    private AssignmentStatus status;
    private GuidanceMode mode;
    @Getter
    @Setter
    @AllArgsConstructor
    @NoArgsConstructor
    @Builder
    public static class StudentInfo {
        private String id;
        private String personCode;
        private String fullName;
        private String dateOfBirth;
        private String classGroup;
        private Boolean gender;
        private String email;
        private String facultyName;
        private String majorName;
    }

    @Getter
    @Setter
    @AllArgsConstructor
    @NoArgsConstructor
    @Builder
    public static class InstructorInfo {
        private String id;
        private String personCode;
        private String fullName;
        private String email;
        private String organization;
        private String position;
        private List<String> degrees;
        private Boolean isInternal;
        private String facultyName;
        private double masterCount;
        private double doctoralCount;
    }

    private List<HistoryInfo> histories;
    @Getter @Setter @AllArgsConstructor @NoArgsConstructor @Builder
    public static class HistoryInfo {
        private ActionType action;
        private String actorId;
        private String note;
        private String createdAt;
    }

}

