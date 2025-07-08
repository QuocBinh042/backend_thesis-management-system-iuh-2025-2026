package vn.fit.iuh.thesis_service.constants.enums;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file GuidanceModeValue.java
 * @date 7/7/2025 10:49 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
public enum GuidanceModeValue {
    INDEPENDENT(1.0),
    CO_SUPERVISOR(0.5),
    PRIMARY(0.6),
    SECONDARY(0.4),
    INTERNAL_SUPERVISOR(1.0),
    EXTERNAL_SUPERVISOR(1.0);

    private final double value;
    GuidanceModeValue(double value) {
        this.value = value;
    }
    public double getValue() {
        return value;
    }
    // Lấy value từ GuidanceMode
    public static double fromGuidanceMode(GuidanceMode mode) {
        if (mode == null) return 1.0;
        try {
            return GuidanceModeValue.valueOf(mode.name()).getValue();
        } catch (Exception e) {
            return 1.0;
        }
    }
}
