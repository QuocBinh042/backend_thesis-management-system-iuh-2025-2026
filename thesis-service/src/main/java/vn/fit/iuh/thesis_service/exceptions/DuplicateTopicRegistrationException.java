package vn.fit.iuh.thesis_service.exceptions;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file DuplicateTopicRegistrationException.java
 * @date 7/8/2025 4:02 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */

public class DuplicateTopicRegistrationException extends RuntimeException {
    public DuplicateTopicRegistrationException(String message) {
        super(message);
    }
}
