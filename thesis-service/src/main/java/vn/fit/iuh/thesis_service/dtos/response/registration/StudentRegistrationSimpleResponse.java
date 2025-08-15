package vn.fit.iuh.thesis_service.dtos.response.registration;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import vn.fit.iuh.thesis_service.constants.enums.AssignmentStatus;
import vn.fit.iuh.thesis_service.constants.enums.GuidanceMode;
import vn.fit.iuh.thesis_service.constants.enums.RegistrationStatus;

import java.time.LocalDate;
import java.util.List;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file StudentRegistrationSimpleResponse.java
 * @date 8/14/2025 11:52 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StudentRegistrationSimpleResponse {
    private String id;
    private RegistrationStatus registrationStatus;
    private LocalDate assignedDate;
    private LocalDate endedDate;
    private StudentInfo student;
    private List<SupervisorInfo> supervisors;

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
    public static class SupervisorInfo {
        private String id;
        private GuidanceMode mode;
        private AssignmentStatus status;
    }
}
