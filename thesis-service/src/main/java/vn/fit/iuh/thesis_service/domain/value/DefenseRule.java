package vn.fit.iuh.thesis_service.domain.value;
import lombok.Getter;

import java.util.Map;
import java.util.HashMap;
/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file DefenseRule.java
 * @date 6/7/2025 12:33 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Getter
public class DefenseRule {
    private final Map<String, Integer> maxAttempts = new HashMap<>();

    public void addDefenseType(String defenseType, int max) {
        maxAttempts.put(defenseType, max);
    }

    public Integer getMaxAttempts(String defenseType) {
        return maxAttempts.get(defenseType);
    }
}
