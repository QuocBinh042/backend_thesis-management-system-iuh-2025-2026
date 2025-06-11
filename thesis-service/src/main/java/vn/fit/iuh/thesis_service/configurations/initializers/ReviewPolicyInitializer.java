package vn.fit.iuh.thesis_service.configurations.initializers;
import org.springframework.stereotype.Component;
import vn.fit.iuh.thesis_service.constants.enums.*;
import vn.fit.iuh.thesis_service.domain.value.DefenseRule;
import vn.fit.iuh.thesis_service.domain.value.ExtensionRule;
import vn.fit.iuh.thesis_service.domain.value.GradingRule;
import vn.fit.iuh.thesis_service.domain.value.ReviewPolicy;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file ReviewPolicyInitializer.java
 * @date 6/8/2025 2:57 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Component
public class ReviewPolicyInitializer {

    public ReviewPolicy initMasterResearchReviewPolicy() {
        return createReviewPolicy(
                "Master Research",
                new GradeConditionConfig("min-gpa", "Điều kiện đạt GPA tích lũy tối thiểu",
                        GradeType.CUMULATIVE_GPA, 5.0f),
                new GradeConditionConfig("proposal-defense", "Điều kiện đạt điểm đề cương",
                        GradeType.PROPOSAL_DEFENSE, 7.0f),
                new GradeConditionConfig("final-defense", "Điều kiện đạt điểm bảo vệ",
                        GradeType.FINAL_DEFENSE, 7.0f),
                new GradeConditionConfig("research-methodology", "Điều kiện đạt điểm phương pháp nghiên cứu",
                        GradeType.RESEARCH_METHODOLOGY, 7.0f),
                new DefenseConfig[] {
                        new DefenseConfig("Proposal Defense", 1),
                        new DefenseConfig("Final Defense", 1)
                },
                new ExtensionConfig[] {
                        new ExtensionConfig(StageKey.PROPOSAL_APPROVAL, 1, 3, true),
                        new ExtensionConfig(StageKey.THESIS_EXECUTION, 2, 6, true)
                }
        );
    }

    public ReviewPolicy initMasterApplicationReviewPolicy() {
        return createReviewPolicy(
                "Master Ứng dụng",
                new GradeConditionConfig("min-gpa", "Điều kiện đạt GPA tích lũy tối thiểu (Master Ứng dụng)",
                        GradeType.CUMULATIVE_GPA, 5.0f),
                new GradeConditionConfig("proposal-defense", "Điều kiện đạt điểm đề cương (Master Ứng dụng)",
                        GradeType.PROPOSAL_DEFENSE, 6.5f),
                new GradeConditionConfig("final-defense", "Điều kiện đạt điểm bảo vệ (Master Ứng dụng)",
                        GradeType.FINAL_DEFENSE, 6.5f),
                null, // No research methodology condition
                new DefenseConfig[] {
                        new DefenseConfig("Proposal Defense", 1),
                        new DefenseConfig("Final Defense", 1)
                },
                new ExtensionConfig[] {
                        new ExtensionConfig(StageKey.PROPOSAL_APPROVAL, 1, 2, false),
                        new ExtensionConfig(StageKey.THESIS_EXECUTION, 1, 3, false)
                }
        );
    }

    public ReviewPolicy initDoctoralReviewPolicy() {
        return createReviewPolicy(
                "Tiến sĩ",
                new GradeConditionConfig("min-gpa", "Điều kiện đạt GPA tích lũy tối thiểu (Tiến sĩ)",
                        GradeType.CUMULATIVE_GPA, 7.0f),
                new GradeConditionConfig("research-plan", "Điều kiện đạt điểm kế hoạch nghiên cứu",
                        GradeType.PROPOSAL_DEFENSE, 8.0f),
                new GradeConditionConfig("thesis-defense", "Điều kiện đạt điểm bảo vệ luận án",
                        GradeType.FINAL_DEFENSE, 8.0f),
                null, // No research methodology condition
                new DefenseConfig[] {
                        new DefenseConfig("Research Plan Defense", 1),
                        new DefenseConfig("Thesis Defense", 1),
                        new DefenseConfig("School Level Defense", 1)
                },
                new ExtensionConfig[] {
                        new ExtensionConfig(StageKey.RESEARCH_PLAN_APPROVAL, 2, 6, true),
                        new ExtensionConfig(StageKey.THESIS_EXECUTION, 3, 12, true)
                }
        );
    }

    private ReviewPolicy createReviewPolicy(
            String policyType,
            GradeConditionConfig gpaConfig,
            GradeConditionConfig proposalConfig,
            GradeConditionConfig defenseConfig,
            GradeConditionConfig methodologyConfig,
            DefenseConfig[] defenseRules,
            ExtensionConfig[] extensionRules) {

        ReviewPolicy reviewPolicy = new ReviewPolicy();
        GradingRule gradingRule = new GradingRule();

        // Add grade conditions
        addGradeCondition(gradingRule, gpaConfig);
        addGradeCondition(gradingRule, proposalConfig);
        addGradeCondition(gradingRule, defenseConfig);
        if (methodologyConfig != null) {
            addGradeCondition(gradingRule, methodologyConfig);
        }

        // Add defense rules
        DefenseRule defenseRule = new DefenseRule();
        for (DefenseConfig config : defenseRules) {
            defenseRule.addDefenseType(config.name(), config.count());
        }

        // Add extension rules
        ExtensionRule extensionRule = new ExtensionRule();
        for (ExtensionConfig config : extensionRules) {
            ExtensionRule.ExtensionStageRule stageRule = new ExtensionRule.ExtensionStageRule();
            stageRule.setMaxExtensionCount(config.maxExtensions());
            stageRule.setDefaultMonthsPerExtension(config.monthsPerExtension());
            stageRule.setAllowExceptionalExtension(config.allowExceptional());
            extensionRule.addExtensionStageRule(config.stageKey(), stageRule);
        }

        reviewPolicy.setGrading(gradingRule);
        reviewPolicy.setDefense(defenseRule);
        reviewPolicy.setExtension(extensionRule);
        return reviewPolicy;
    }

    private void addGradeCondition(GradingRule gradingRule, GradeConditionConfig config) {
        if (config == null) return;

        GradingRule.GradeCondition condition = new GradingRule.GradeCondition();
        condition.setDescription(config.description());
        condition.setGradeType(config.gradeType());
        condition.setMinRequiredValue(config.minValue());
        gradingRule.addGradeCondition(config.key(), condition);
    }

    // Configuration record classes
    private record GradeConditionConfig(
            String key, String description, GradeType gradeType, float minValue
    ) {}

    private record DefenseConfig(String name, int count) {}

    private record ExtensionConfig(
            StageKey stageKey, int maxExtensions, int monthsPerExtension, boolean allowExceptional
    ) {}
}