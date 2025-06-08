package vn.fit.iuh.thesis_service.domain.value;

import lombok.Getter;
import lombok.Setter;
import vn.fit.iuh.thesis_service.constants.enums.GradeType;

import java.util.Map;
import java.util.HashMap;
/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file GradingRule.java
 * @date 6/7/2025 12:33 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Getter
@Setter
public class GradingRule {
    private final Map<String, GradeCondition> conditions = new HashMap<>();

    public void addGradeCondition(String conditionId, GradeCondition condition) {
        conditions.put(conditionId, condition);
    }

    public boolean isSatisfied(Map<GradeType, Float> studentGrades) {
        return conditions.values().stream()
                .allMatch(c -> {
                    Float actual = studentGrades.get(c.getGradeType());
                    return c.evaluate(actual);
                });
    }

    @Getter @Setter
    public static class GradeCondition {
        private String description;
        private GradeType gradeType;
        private Float minRequiredValue;

        public boolean evaluate(Float actualGrade) {
            return actualGrade != null && actualGrade >= minRequiredValue;
        }
    }
}