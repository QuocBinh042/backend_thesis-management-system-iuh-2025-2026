package vn.fit.iuh.thesis_service.dtos.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import vn.fit.iuh.thesis_service.constants.enums.DocumentStatus;
import vn.fit.iuh.thesis_service.domain.value.StudentMilestone;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file StudentResponse.java
 * @date 6/8/2025 5:01 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class StudentResponse {
    private String id;
    private String fullName;
    private String email;
    private LocalDate dateOfBirth;
    private String cohortId;
    private String departmentId;
    private String registeredTopicId;
    private String supervisorId;
    private String proposalId;
    private String thesisId;
    private Integer accumulatedCredits;
    private Boolean englishCompleted;
    private Float avgGrade;
    private List<StudentMilestone> milestones;
    private DocumentStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private String createdBy;
    private String updatedBy;
} 