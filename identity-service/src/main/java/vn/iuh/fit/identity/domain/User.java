package vn.iuh.fit.identity.domain;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;
import vn.iuh.fit.identity.constants.AcademicDegree;
import vn.iuh.fit.identity.constants.ProgramEnum;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file User.java
 * @date 5/7/2025 3:45 AM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Document(collection = "users")
public class User extends Auditable {
    @Id
    private String id;
    @Field(name = "person_code")
    private String username;
    @Field(name = "full_name")
    private String fullName;
    @Field(name = "email")
    private String email;
    @Field(name = "date_of_birth")
    private LocalDate dateOfBirth;
    @Field(name = "gender")
    private Boolean gender;
    @Field(name = "password")
    private String password;
    @Field(name = "faculty_id")
    private String facultyId;
    //    @Field(name = "faculty_name")
//    private String facultyName;
    @Field(name = "enabled")
    private boolean enabled = false;
    @Field(name = "roles")
    private Set<String> roles;


    //student
    @Field(name = "programId")
    private String programId;
    @Field(name = "cohort_id")
    private String cohortId;
    @Field(name = "cohort_name")
    private String cohortName;
    @Field(name = "cohort_graduation_year")
    private Long cohortGraduationYear;
    @Field(name = "cohort_intake_year")
    private Long cohortIntakeYear;
    @Field(name = "major_id")
    private String majorId;
    @Field(name = "major_name")
    private String majorName;
    @Field(name = "class_group_id")
    private String classGroupId;
    @Field(name = "class_name")
    private String className;
    @Field(name = "milestones")
    private List<String> milestones;
    @Field(name = "registered_topic_id")
    private String registeredTopicId;
    @Field(name = "topic_title")
    private String topicTitle;
    @Field(name = "proposal_id")
    private String proposalId;
    @Field(name = "thesis_id")
    private String thesisId;

    //supervisor
    @Field(name = "organization")
    private String organization;
    @Field(name = "position")
    private String position;
    @Field(name = "degrees")
    @JsonFormat(shape = JsonFormat.Shape.STRING)
    private List<AcademicDegree> degrees;

    @Field(name = "phone_number")
    private String phoneNumber;
    @Field(name = "is_internal")
    private Boolean isInternal;
    @Field(name = "is_approved")
    private Boolean isApproved;
    @Field(name = "master_student_count")
    private Double masterStudentCount;
    @Field(name = "doctoral_student_count")
    private Double doctoralStudentCount;

    @Field(name = "academic_history")
    private List<AcademicRecord> academicHistory = new ArrayList<>();
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class AcademicRecord {
        @Field(name = "effective_date")
        private LocalDateTime effectiveDate;

        @Field(name = "organization")
        private String organization;

        @Field(name = "position")
        private String position;

        @Field(name = "degrees")
        private List<AcademicDegree> degrees;
    }
}
