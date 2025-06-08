package vn.fit.iuh.thesis_service.domain.value;

import lombok.Data;
import vn.fit.iuh.thesis_service.constants.enums.CommitteeRole;

import java.util.Map;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file CommitteeRules.java
 * @date 6/4/2025 12:08 AM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Data
public class CommitteeRules {
    private int minMembers;
    private int maxMembers;
    private boolean externalRequiredOverall;
    private Map<CommitteeRole, CommitteeRoleRule> rolesPattern;
    private String note;
}
