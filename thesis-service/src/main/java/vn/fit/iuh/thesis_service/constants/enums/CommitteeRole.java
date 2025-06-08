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

    CHAIR("CT", "Chủ tịch"),
    SECRETARY("TK", "Thư ký"),
    REVIEWER("PB", "Phản biện"),
    MEMBER("UV", "Ủy viên"),
    OTHER("KHAC", "Vai trò khác");

    private final String code;
    private final String label;

    public static CommitteeRole fromCode(String code) {
        for (CommitteeRole role : values()) {
            if (role.code.equalsIgnoreCase(code)) {
                return role;
            }
        }
        throw new IllegalArgumentException("Unknown CommitteeRole code: " + code);
    }

    @Override
    public String toString() {
        return label;
    }
}

