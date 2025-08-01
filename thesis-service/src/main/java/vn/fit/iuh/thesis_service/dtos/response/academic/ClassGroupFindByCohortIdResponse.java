package vn.fit.iuh.thesis_service.dtos.response.academic;

import lombok.*;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file ClassGroupFindByCohortIdResponse.java
 * @date 6/19/2025 1:33 AM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ClassGroupFindByCohortIdResponse {
    private String id;

    private String code;

    private String name;

    private String cohortId;

    private String majorId;

    private boolean isActive;
}
