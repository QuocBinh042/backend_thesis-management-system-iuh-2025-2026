package vn.fit.iuh.thesis_service.exceptions;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file NotFoundException.java
 * @date 6/22/2025 12:04 AM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */

public class NotFoundException extends RuntimeException {
    public NotFoundException(String message) {
        super(message);
    }
}
