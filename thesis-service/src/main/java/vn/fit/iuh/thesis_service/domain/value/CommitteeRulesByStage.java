package vn.fit.iuh.thesis_service.domain.value;

import lombok.Data;
import vn.fit.iuh.thesis_service.constants.enums.StageKey;

import java.util.HashMap;
import java.util.Map;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file CommitteeRulesByStage.java
 * @date 6/4/2025 12:11 AM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Data
public class CommitteeRulesByStage {
    private Map<StageKey, CommitteeRules> rulesByStage = new HashMap<>();
}
