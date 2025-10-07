package vn.fit.iuh.thesis_service.domain.evaluation;

import lombok.*;
import org.springframework.data.mongodb.core.mapping.Field;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file CriteriaItem.java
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
public class CriteriaItem {

    private String name;

    private String description;

    private Integer priority;

    @Field(name = "max_score")
    private Double maxScore;
}