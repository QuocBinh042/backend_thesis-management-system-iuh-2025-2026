package vn.iuh.fit.identity.domain.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.mongodb.core.mapping.Field;

import vn.iuh.fit.identity.constants.AcademicDegree;
import vn.iuh.fit.identity.constants.ProgramEnum;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file ResSignInDTO.java
 * @date 6/3/2025 10:29 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */

@Getter
@Setter
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ResSignInDTO {
    private String id;
    private String username;
    private String fullName;
    private String email;
    private LocalDate dateOfBirth;
    private Boolean gender;    
    private String facultyId;
    private String facultyName;
    private boolean enabled;    
    private Set<String> roles;
    
    @JsonInclude
    private String accessToken;
    @JsonInclude
    private String refreshToken;

    //student
    private ProgramEnum program;
    private String cohortId;
    private String cohortName;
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
    private boolean isInternal;
    private boolean isApproved;
    private List<String> masterStudentIds;
    private List<String> doctoralStudentIds;
    private Double masterStudentCount;
    private Double doctoralStudentCount;
    
}
