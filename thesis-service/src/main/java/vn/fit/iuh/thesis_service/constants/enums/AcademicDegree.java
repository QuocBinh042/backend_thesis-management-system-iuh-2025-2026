package vn.fit.iuh.thesis_service.constants.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file AcademicDegree.java
 * @date 6/4/2025 12:04 AM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Getter
@AllArgsConstructor
public enum AcademicDegree {
    MASTER("ThS", "Thạc sĩ"),   
    ASSOCIATE_PROFESSOR("PGS", "Phó Giáo sư"),
    PROFESSOR("GS", "Giáo sư"),
    DOCTOR_OF_SCIENCE("TSKH", "Tiến sĩ Khoa học"),
    DOCTOR("TS", "Tiến sĩ");
    
    private final String code;
    private final String label;

    public static AcademicDegree fromCode(String code) {
        for (AcademicDegree d : values()) {
            if (d.code.equalsIgnoreCase(code)) return d;
        }
        throw new IllegalArgumentException("Unknown code: " + code);
    }
}
