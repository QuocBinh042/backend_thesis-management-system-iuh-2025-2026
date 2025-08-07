package vn.fit.iuh.thesis_service.domain.academic;

import lombok.Getter;
import lombok.Setter;
import vn.fit.iuh.thesis_service.constants.enums.StageKey;

import java.util.Map;
import java.util.HashMap;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file ExtensionRule.java
 * @date 6/7/2025 12:34 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Getter
@Setter
public class ExtensionRule {
    private Map<StageKey, ExtensionStageRule> stageRules = new HashMap<>();

    /**
     * Thêm/cập nhật cấu hình gia hạn cho từng stage
     */
    public void addExtensionStageRule(StageKey stageKey, ExtensionStageRule rule) {
        stageRules.put(stageKey, rule);
    }

    /**
     * Lấy rule cho stage
     */
    public ExtensionStageRule getExtensionStageRule(StageKey stageKey) {
        return stageRules.get(stageKey);
    }

    @Getter
    @Setter
    public static class ExtensionStageRule {
        private int maxExtensionCount;
        private int defaultMonthsPerExtension;
        private boolean allowExceptionalExtension;
    }
}
