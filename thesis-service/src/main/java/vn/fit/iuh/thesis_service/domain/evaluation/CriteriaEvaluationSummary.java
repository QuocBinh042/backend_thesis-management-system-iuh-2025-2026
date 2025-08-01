package vn.fit.iuh.thesis_service.domain.evaluation;

import lombok.*;
import org.springframework.data.mongodb.core.mapping.Field;
import vn.fit.iuh.thesis_service.constants.enums.AchievementLevel;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file CriteriaEvaluationSummary.java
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
public class CriteriaEvaluationSummary {

    private String id;

    @Field(name = "criteria_id")
    private String criteriaId;

    @Field(name = "average_score")
    private Double averageScore;

    @Field(name = "max_score")
    private Double maxScore;

    @Field(name = "achievement_level")
    private AchievementLevel achievementLevel;

    @Field(name = "evaluator_count")
    private Integer evaluatorCount;
}