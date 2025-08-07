package vn.iuh.fit.identity.exceptions;

import lombok.Getter;
import vn.iuh.fit.identity.domain.response.ErrorResponse;

import java.util.List;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file BulkStudentSaveException.java
 * @date 6/22/2025 2:36 AM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */

@Getter
public class BulkStudentSaveException extends RuntimeException {
    private final List<ErrorResponse.ErrorDetail> errors;

    public BulkStudentSaveException(String message, List<ErrorResponse.ErrorDetail> errors) {
        super(message);
        this.errors = errors;
    }

}
