package vn.iuh.fit.identity.domain.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.*;
import vn.iuh.fit.identity.constants.AcademicDegree;
import vn.iuh.fit.identity.domain.Auditable;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file ResUserByIdDTO.java
 * @date 7/2/2025 2:10 AM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@Builder
public class ResUserByIdDTO extends Auditable {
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
    private Double masterStudentCount;
    private Double doctoralStudentCount;

}

