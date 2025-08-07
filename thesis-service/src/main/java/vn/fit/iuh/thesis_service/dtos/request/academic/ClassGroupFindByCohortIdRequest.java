package vn.fit.iuh.thesis_service.dtos.request.academic;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file ClassGroupFindByCohortIdRequest.java
 * @date 6/19/2025 2:21 AM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class ClassGroupFindByCohortIdRequest {
    private String cohortCode;
    private String majorCode;
}
