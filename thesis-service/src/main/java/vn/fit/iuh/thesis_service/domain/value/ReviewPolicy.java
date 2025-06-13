package vn.fit.iuh.thesis_service.domain.value;

import lombok.*;
import vn.fit.iuh.thesis_service.domain.Auditable;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file ReviewPolicy.java
 * @date 6/7/2025 1:24 AM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ReviewPolicy extends Auditable {
    private GradingRule grading;
    private DefenseRule defense;
    private ExtensionRule extension;
}
