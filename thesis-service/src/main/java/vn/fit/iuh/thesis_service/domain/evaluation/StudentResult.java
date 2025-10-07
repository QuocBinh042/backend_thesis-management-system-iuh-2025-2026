package vn.fit.iuh.thesis_service.domain.evaluation;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;
import vn.fit.iuh.thesis_service.constants.enums.SessionResult;
import vn.fit.iuh.thesis_service.domain.Auditable;
import vn.fit.iuh.thesis_service.domain.committee.PresentationSchedule;
import vn.fit.iuh.thesis_service.domain.committee.RoleAssignment;

import java.util.ArrayList;
import java.util.List;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file StudentResult.java
 * @date 8/1/2025 7:24 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Document(collection = "student_results")
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
public class StudentResult extends Auditable {

    @Id
    private String id;

    @Field(name = "student_id")
    private String studentId;

    @Field(name = "role_assignments")
    @Builder.Default
    private List<RoleAssignment> roleAssignments = new ArrayList<>();

    @Field(name = "final_result")
    private SessionResult finalResult;

    @Field(name = "final_score")
    private Double finalScore;

    @Builder.Default
    private List<String> recommendations = new ArrayList<>();

    @Field(name = "presentation_schedule")
    private PresentationSchedule presentationSchedule;

    @Field(name = "criteria_evaluation_summary")
    @Builder.Default
    private List<CriteriaEvaluationSummary> criteriaEvaluationSummary = new ArrayList<>();
}