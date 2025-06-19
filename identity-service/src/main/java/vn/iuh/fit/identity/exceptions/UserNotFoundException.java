package vn.iuh.fit.identity.exceptions;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file UserNotFoundException.java
 * @date 5/7/2025 5:57 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */

public class UserNotFoundException extends RuntimeException {

    public UserNotFoundException(String message) {
        super(message);
    }
}
