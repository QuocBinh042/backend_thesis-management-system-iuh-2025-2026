package vn.fit.iuh.thesis_service.domain.academic;

import lombok.*;
import vn.fit.iuh.thesis_service.constants.enums.StageKey;
import org.springframework.data.mongodb.core.mapping.Field;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file StageMeta.java
 * @date 6/22/2025 2:12 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class StageMeta{
    @Field(name = "stage_key")
    private StageKey stageKey;
    private String label;
    private Integer duration;
}