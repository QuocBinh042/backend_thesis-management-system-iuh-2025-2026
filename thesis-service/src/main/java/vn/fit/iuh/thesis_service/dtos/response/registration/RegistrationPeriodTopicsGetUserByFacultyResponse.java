package vn.fit.iuh.thesis_service.dtos.response.registration;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.*;
import vn.fit.iuh.thesis_service.constants.enums.AcademicDegree;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file RegistrationPeriodTopicsGetUserByFacultyResponse.java
 * @date 7/8/2025 12:16 AM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class RegistrationPeriodTopicsGetUserByFacultyResponse {
    private String id;
    private String name;
    private Instant startTime;
    private Instant endTime;
    private String facultyId;
    private String facultyName;
    private List<String> programIds;
    private String description;
    private boolean active;
    private String createdBy;
    private Instant createdAt;
    private String updatedBy;
    private Instant updatedAt;
    private List<Instructor> instructors;

    @Getter
    @Setter
    @AllArgsConstructor
    @NoArgsConstructor
    @Builder
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class Instructor {
        private String id;
        private String username;
        private String fullName;
        private String email;
        private LocalDate dateOfBirth;
        private Boolean gender;
        private String facultyId;
        private String facultyName;
        private boolean enabled = false;
        private Set<String> roles;
        private Set<String> permissions;


        //student
        private String programId;
        private String cohortId;
        private String cohortName;
        private Long cohortGraduationYear;
        private Long cohortIntakeYear;
        private String majorId;
        private String majorName;
        private String classGroupId;
        private String className;
        private List<String> milestones;
        private String registeredTopicId;
        private String topicTitle;
        private String proposalId;
        private String thesisId;

        //supervisor
        private String organization;
        private String position;
        private List<AcademicDegree> degrees;
        private Boolean isInternal;
        private Boolean isApproved;
    }
}
