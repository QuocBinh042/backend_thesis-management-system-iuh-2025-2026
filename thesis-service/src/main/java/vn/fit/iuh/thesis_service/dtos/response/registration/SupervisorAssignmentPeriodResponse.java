package vn.fit.iuh.thesis_service.dtos.response.registration;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import vn.fit.iuh.thesis_service.constants.enums.AcademicDegree;

import java.time.Instant;
import java.util.List;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file SupervisorAssignmentPeriodResponse.java
 * @date 7/1/2025 3:52 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class SupervisorAssignmentPeriodResponse {
    private String id;
    private String registrationName;
    private Instant startDate;
    private Instant endDate;
    private String description;
    private List<String> programIds;
    private List<InstructorInfo> instructors;
    private boolean enabled;
    private Instant createdAt;
    private Instant updatedAt;
    private String createdBy;
    private String updatedBy;

    @Getter
    @Setter
    @AllArgsConstructor
    @NoArgsConstructor
    public static class InstructorInfo {
        private String id;
        private String fullName;
        private String email;
        private String organization;
        private String position;
        private List<AcademicDegree> degrees;
        private Boolean isInternal;
        private String facultyName;
    }
} 