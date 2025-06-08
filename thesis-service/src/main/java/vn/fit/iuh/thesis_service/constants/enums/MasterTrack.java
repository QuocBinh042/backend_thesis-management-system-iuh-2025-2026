package vn.fit.iuh.thesis_service.constants.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file MasterTrack.java
 * @date 6/4/2025 12:03 AM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Getter
@AllArgsConstructor
public enum MasterTrack {
    RESEARCH("Nghiên cứu"),
    APPLICATION("Ứng dụng");

    private final String label;

    public static MasterTrack fromName(String name) {
        return MasterTrack.valueOf(name.toUpperCase());
    }

    @Override
    public String toString() {
        return label;
    }
}
