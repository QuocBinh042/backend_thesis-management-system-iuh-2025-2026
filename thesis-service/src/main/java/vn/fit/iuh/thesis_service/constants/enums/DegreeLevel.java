package vn.fit.iuh.thesis_service.constants.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file DegreeLevel.java
 * @date 6/4/2025 12:03 AM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Getter
@AllArgsConstructor
public enum DegreeLevel {

    MASTER("ThS", "Thạc sĩ"),
    DOCTORAL("TS", "Tiến sĩ");

    private final String code;
    private final String label;

    public static DegreeLevel fromCode(String code) {
        for (DegreeLevel level : values()) {
            if (level.code.equalsIgnoreCase(code)) {
                return level;
            }
        }
        throw new IllegalArgumentException("Unknown DegreeLevel code: " + code);
    }

    @Override
    public String toString() {
        return label;
    }
}

