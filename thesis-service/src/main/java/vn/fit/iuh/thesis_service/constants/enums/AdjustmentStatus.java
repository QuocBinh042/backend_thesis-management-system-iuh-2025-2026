package vn.fit.iuh.thesis_service.constants.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file AdjustmentStatus.java
 * @date 12/3/2025 5:00 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Getter
@AllArgsConstructor
public enum AdjustmentStatus {

    PENDING("Đang chờ duyệt"),
    APPROVED("Đã duyệt"),
    REJECTED("Từ chối");

    private final String label;

    public static AdjustmentStatus fromName(String name) {
        try {
            return AdjustmentStatus.valueOf(name.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Invalid AdjustmentStatus: " + name);
        }
    }

}

