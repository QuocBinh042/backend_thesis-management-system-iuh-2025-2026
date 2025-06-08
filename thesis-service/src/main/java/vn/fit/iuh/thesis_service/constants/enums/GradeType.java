package vn.fit.iuh.thesis_service.constants.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file GradeType.java
 * @date 6/7/2025 1:35 AM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Getter
@AllArgsConstructor
public enum GradeType {
    CUMULATIVE_GPA("Điểm tích lũy"),
    PROPOSAL_DEFENSE("Bảo vệ đề cương"),
    FINAL_DEFENSE("Bảo vệ luận văn"),
    RESEARCH_METHODOLOGY("Phương pháp nghiên cứu");

    private final String label;

    public static GradeType fromName(String name) {
        return GradeType.valueOf(name.toUpperCase());
    }

    @Override
    public String toString() {
        return label;
    }
}
