package vn.fit.iuh.thesis_service.dtos.request.academic;

import lombok.*;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file CohortFindByNameRequest.java
 * @date 6/17/2025 1:21 AM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class CohortFindByNameRequest {
    private String name;
}
