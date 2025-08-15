package vn.fit.iuh.thesis_service.dtos.response.registration;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import vn.fit.iuh.thesis_service.constants.enums.*;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file StudentRegistrationDetailResponse.java
 * @date 8/6/2025 12:32 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StudentRegistrationByPeriodResponse {
    private String id;
    private RegistrationStatus registrationStatus;
    private LocalDate assignedDate;
    private LocalDate endedDate;
    private StudentInfo student;
    private TopicInfo topic;
    private List<SupervisorInfo> supervisors;
    private Instant createdAt;
    private Instant updatedAt;
    private String createdBy;
    private String updatedBy;
    @Data
    @Builder
    public static class StudentInfo {
        private String id;
        private String personCode;
        private String fullName;
        private String dateOfBirth;
        private String classGroup;
        private Boolean gender;
        private String email;
        private String facultyId;
        private String facultyName;
        private String majorName;
        private String cohortName;
    }

    @Data
    @Builder
    public static class TopicInfo {
        private String id;
        private String title;
        private String titleEn;
        private AssignmentStatus status;
    }

    @Data
    @Builder
    public static class SupervisorInfo {
        private String id;
        private String personCode;
        private String fullName;
        private String email;
        private String phoneNumber;
        private String organization;
        private GuidanceMode mode;
        private AssignmentStatus status;
        private List<AcademicDegree> degrees;
        private Double masterStudentCount;
        private Double doctoralStudentCount;

    }
}