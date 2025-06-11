package vn.fit.iuh.thesis_service.constants.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file CommitteeRole.java
 * @date 6/4/2025 12:07 AM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Getter
@AllArgsConstructor
public enum CommitteeRole {

    CHAIR("Chủ tịch"),
    SECRETARY("Thư ký"),
    REVIEWER("Phản biện"),
    MEMBER("Ủy viên"),
    OTHER("Vai trò khác");

    private final String label;

}

