package vn.iuh.fit.document_service.enums;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file DocumentRole.java
 * @date 12/2025
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
public enum DocumentRole {
    STUDENT_MASTER,
    STUDENT_DOCTORAL,
    LECTURER_ADVISOR,
    POSTGRADUATE_STAFF,
    DEPARTMENT_STAFF,
    SUPER_ADMIN,
    INSTRUCTOR,
    COMMITTEE_MEMBER,
    LECTURER;

    /**
     * Lấy tất cả các role names dưới dạng String
     * @return List các role names
     */
    public static List<String> getAllRoleNames() {
        return Arrays.stream(DocumentRole.values())
                .map(Enum::name)
                .collect(Collectors.toList());
    }

    /**
     * Kiểm tra xem role có hợp lệ không
     * @param roleName tên role cần kiểm tra
     * @return true nếu hợp lệ, false nếu không
     */
    public static boolean isValidRole(String roleName) {
        if (roleName == null || roleName.trim().isEmpty()) {
            return false;
        }
        try {
            DocumentRole.valueOf(roleName.trim().toUpperCase());
            return true;
        } catch (IllegalArgumentException e) {
            return false;
        }
    }
}

