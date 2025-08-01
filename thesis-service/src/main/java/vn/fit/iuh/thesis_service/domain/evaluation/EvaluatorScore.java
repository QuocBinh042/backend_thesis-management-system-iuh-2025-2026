package vn.fit.iuh.thesis_service.domain.evaluation;

import lombok.*;
import org.springframework.data.mongodb.core.mapping.Field;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file EvaluatorScore.java
 * @date 8/1/2025 7:24 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
public class EvaluatorScore {

    private String id;

    @Field(name = "criteria_scores")
    @Builder.Default
    private List<CriteriaScore> criteriaScores = new ArrayList<>();

    @Field(name = "total_score")
    private Double totalScore;

    private String comments;

    @Field(name = "submission_date")
    private LocalDate submissionDate;
}