package vn.fit.iuh.thesis_service.exceptions;

/**
 * @file ConflictException.java
 * @author IUH Software Development Team
 * @date 7/7/2025 4:46 AM
 * @version 1.0
 * @project Thesis Management System
 * @since 1.0
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 */
 
public class ConflictException extends RuntimeException {
  public ConflictException(String message) {
    super(message);
  }
}
