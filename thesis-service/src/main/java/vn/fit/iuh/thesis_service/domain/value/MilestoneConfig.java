package vn.fit.iuh.thesis_service.domain.value;

import lombok.Data;
import vn.fit.iuh.thesis_service.constants.enums.StageKey;
import org.springframework.data.mongodb.core.mapping.Field;
import java.util.HashMap;
import java.util.Map;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file MilestoneConfig.java
 * @date 6/4/2025 12:09 AM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Data
public class MilestoneConfig {
    @Field(name = "stage_configs")
    private Map<StageKey, StageConfig> stageConfigs = new HashMap<>();
}
