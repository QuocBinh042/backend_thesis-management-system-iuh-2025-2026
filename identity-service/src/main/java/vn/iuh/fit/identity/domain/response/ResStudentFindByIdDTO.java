package vn.iuh.fit.identity.domain.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file ResStudentFindByIdDTO.java
 * @date 7/8/2025 1:33 AM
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
public class ResStudentFindByIdDTO {
    private String id;
    private String username;
    private String fullName;
    private String email;
    private LocalDate dateOfBirth;
    private Boolean gender;
    private String facultyId;
    private String facultyName;
    private boolean enabled;
    private String programId;
    private String programName;
    private String descriptionProgram;
    private String cohortId;
    private String cohortName;
    private Long cohortGraduationYear;
    private Long cohortIntakeYear;
    private String majorId;
    private String majorName;
    private String majorCode;
    private String classGroupId;
    private String className;
    private List<String> milestones;
    private String registeredTopicId;
    private String topicTitle;
    private String proposalId;
    private String thesisId;
}
