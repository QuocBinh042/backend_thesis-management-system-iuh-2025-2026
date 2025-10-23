package vn.fit.iuh.thesis_service.constants.enums;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file GuidanceModeValue.java
 * @date 7/7/2025 10:49 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 * 
 */
public enum GuidanceModeValue {
    // Các mode dành cho Tiến sĩ
    INDEPENDENT,        // Hướng dẫn độc lập
    PRIMARY,            // Chính trong mô hình chính–phụ
    SECONDARY,          // Phụ trong mô hình chính–phụ
    CO_INSTRUCTOR,      // Đồng hướng dẫn (cùng vai trò)
    
    // Các mode dành cho Thạc sĩ
    INTERNAL_INSTRUCTOR, // Người hướng dẫn trong trường
    EXTERNAL_INSTRUCTOR  // Người hướng dẫn ngoài trường
}
