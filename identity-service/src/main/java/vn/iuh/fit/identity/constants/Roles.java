package vn.iuh.fit.identity.constants;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file Roles.java
 * @date 6/13/2025 11:54 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City
 *            (IUH). All rights reserved.
 * @since 1.0
 */

public enum Roles {
    STUDENT,
    STUDENT_MASTER,
    STUDENT_MASTER_APPLICATION,
    STUDENT_MASTER_RESEARCH,
    STUDENT_DOCTORAL,
    SUPER_ADMIN,
    INSTRUCTOR,
    DEPARTMENT_STAFF,
    LECTURER_ADVISOR,
    LECTURER,
    POSTGRADUATE_STAFF,
    COMMITTEE_MEMBER;
    @Override
    public String toString() {
        return name().toUpperCase();
    }
}
