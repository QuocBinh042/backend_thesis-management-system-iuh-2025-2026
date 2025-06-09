package vn.fit.iuh.thesis_service.constants.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file MilestoneStatus.java
 * @date 6/6/2025 11:53 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Getter
@AllArgsConstructor
public enum MilestoneStatus {
    NOT_STARTED("Chưa bắt đầu"),
    IN_PROGRESS("Đang thực hiện"),
    SUBMITTED_ON_TIME("Đã nộp đúng hạn"),
    SUBMITTED_LATE("Đã nộp trễ"),
    LATE_PENDING_APPROVAL("Trễ – đang chờ duyệt"),
    EXTENDED("Đã được gia hạn"),
    FAILED("Không đạt");

    private final String label;

    public static MilestoneStatus fromName(String name) {
        return MilestoneStatus.valueOf(name.toUpperCase());
    }

    @Override
    public String toString() {
        return label;
    }
}

