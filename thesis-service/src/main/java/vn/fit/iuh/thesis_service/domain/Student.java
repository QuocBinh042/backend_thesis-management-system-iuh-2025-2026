package vn.fit.iuh.thesis_service.domain;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;
import vn.fit.iuh.thesis_service.constants.enums.DocumentStatus;
import vn.fit.iuh.thesis_service.domain.value.StudentMilestone;

import java.time.LocalDate;
import java.util.List;
/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file Student.java
 * @date 6/8/2025 4:20 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Document("students")
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class Student extends Auditable{
    @Id
    private String id;
    @Field(name = "full_name")
    private String fullName;

    private String email;

    @Field(name = "date_of_birth")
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
}
