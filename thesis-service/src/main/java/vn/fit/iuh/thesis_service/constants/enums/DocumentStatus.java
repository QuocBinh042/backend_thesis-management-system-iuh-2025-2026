package vn.fit.iuh.thesis_service.constants.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file DocumentStatus.java
 * @date 6/8/2025 4:21 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Getter
@AllArgsConstructor
public enum DocumentStatus {

    IN_PROGRESS("Đang thực hiện"),
    SUBMITTED("Đã nộp"),
    APPROVED("Đã duyệt"),
    REJECTED("Bị từ chối"),
    COMPLETED("Hoàn tất");

    private final String label;

    public static DocumentStatus fromName(String name) {
        try {
            return DocumentStatus.valueOf(name.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Invalid DocumentStatus: " + name);
        }
    }

    @Override
    public String toString() {
        return label;
    }
}

