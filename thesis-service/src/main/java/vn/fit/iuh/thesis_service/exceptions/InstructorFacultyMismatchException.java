package vn.fit.iuh.thesis_service.exceptions;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file InstructorFacultyMismatchException.java
 * @date 7/3/2025 4:29 AM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */

public class InstructorFacultyMismatchException extends RuntimeException {
    public InstructorFacultyMismatchException(String message) {
        super(message);
    }
}
