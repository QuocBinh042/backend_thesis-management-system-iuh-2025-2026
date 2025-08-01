package vn.fit.iuh.thesis_service.domain.evaluation;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import java.util.ArrayList;
import java.util.List;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file StudentScoringData.java
 * @date 8/1/2025 7:24 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Document(collection = "student_scoring_data")
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
public class StudentScoringData {

    @Id
    private String id;

    @Field(name = "student_id")
    private String studentId;

    @Field(name = "evaluator_scores")
    @Builder.Default
    private List<EvaluatorScore> evaluatorScores = new ArrayList<>();

    @Field(name = "calculation_method")
    private String calculationMethod;
}