package vn.fit.iuh.thesis_service.dtos.response;

import lombok.*;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Field;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file ClassGroupFindByCohortIdAndMajorIdResponse.java
 * @date 6/22/2025 12:34 AM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ClassGroupFindByCohortIdAndMajorIdResponse {
    private String id;

    private String code;

    private String name;

    private String cohortId;

    private String majorId;

    private boolean active;
}
