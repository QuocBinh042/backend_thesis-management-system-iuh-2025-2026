package vn.fit.iuh.thesis_service.domain.value;

import lombok.Data;
import vn.fit.iuh.thesis_service.constants.enums.AcademicDegree;

import java.util.List;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file CommitteeRoleRule.java
 * @date 6/4/2025 12:08 AM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Data
public class CommitteeRoleRule {
    private int minMembers;
    private int maxMembers;
    private boolean externalAllowed;
    private List<AcademicDegree> requiredDegrees;
}
