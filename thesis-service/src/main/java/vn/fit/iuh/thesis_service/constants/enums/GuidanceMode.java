package vn.fit.iuh.thesis_service.constants.enums;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file GuidanceMode.java
 * @date 6/10/2025 12:36 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
public enum GuidanceMode {
    // Các mode dành cho Tiến sĩ
    INDEPENDENT,        // Hướng dẫn độc lập
    PRIMARY,            // Chính trong mô hình chính–phụ
    SECONDARY,          // Phụ trong mô hình chính–phụ
    CO_INSTRUCTOR,      // Đồng hướng dẫn (cùng vai trò)

    // Các mode chỉ dành cho Thạc sĩ
    INTERNAL_INSTRUCTOR, // Người hướng dẫn trong trường
    EXTERNAL_INSTRUCTOR  // Người hướng dẫn ngoài trường (đề xuất)
}
