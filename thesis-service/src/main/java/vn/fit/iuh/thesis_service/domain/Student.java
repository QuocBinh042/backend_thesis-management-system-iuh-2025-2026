package vn.fit.iuh.thesis_service.domain;

import lombok.*;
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
@Builder
public class Student extends Auditable{
    @Id
    private String id;

    private String userId;

    private String cohortId;
    private String cohortName;

    private String departmentId;
    private String departmentName;

    private String majorId;
    private String majorName;

    private String classGroupId;
    private String className;

    private String registeredTopicId;
    private String topicTitle;
    private String proposalId;
    private String thesisId;

    private Integer accumulatedCredits;

    private Boolean englishCompleted;

    private Float avgGrade;

    private DocumentStatus status;

    private List<StudentMilestone> milestones;

}
