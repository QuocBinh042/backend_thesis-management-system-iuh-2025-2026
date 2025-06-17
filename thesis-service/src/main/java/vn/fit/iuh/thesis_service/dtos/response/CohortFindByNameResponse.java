package vn.fit.iuh.thesis_service.dtos.response;

import lombok.*;
import org.springframework.data.mongodb.core.mapping.Field;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file CohortFindByNameResponse.java
 * @date 6/17/2025 1:20 AM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class CohortFindByNameResponse {
    private String id;
    private String name;
    private Integer intakeYear;
    private Integer graduationYear;
}
