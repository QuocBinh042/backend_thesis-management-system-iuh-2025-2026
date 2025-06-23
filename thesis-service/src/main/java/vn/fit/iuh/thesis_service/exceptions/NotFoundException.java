package vn.fit.iuh.thesis_service.exceptions;

/**
 * @file NotFoundException.java
 * @author IUH Software Development Team
 * @date 6/22/2025 12:04 AM
 * @version 1.0
 * @project Thesis Management System
 * @since 1.0
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 */
 
public class NotFoundException extends RuntimeException {
  public NotFoundException(String message) {
    super(message);
  }
}
