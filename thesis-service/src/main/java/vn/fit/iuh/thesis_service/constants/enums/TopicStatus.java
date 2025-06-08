package vn.fit.iuh.thesis_service.constants.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file TopicStatus.java
 * @date 6/8/2025 4:21 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Getter
@AllArgsConstructor
public enum TopicStatus {
    PUBLISHED("Đã công bố"),
    APPROVED("Đã phê duyệt"),
    REJECTED("Bị từ chối");

    private final String label;

    public static TopicStatus fromName(String name) {
        return TopicStatus.valueOf(name.toUpperCase());
    }

    @Override
    public String toString() {
        return label;
    }
}
