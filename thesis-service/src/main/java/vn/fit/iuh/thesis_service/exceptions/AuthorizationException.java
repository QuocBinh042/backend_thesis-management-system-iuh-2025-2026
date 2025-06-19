package vn.fit.iuh.thesis_service.exceptions;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;

import java.util.List;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file AuthorizationException.java
 * @date 6/14/2025 10:11 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
public class AuthorizationException extends RuntimeException {
    private final String errorCode;

    public AuthorizationException(String message) {
        super(message);
        this.errorCode = "AUTHORIZATION_FAILED";
    }

    public AuthorizationException(String message, String errorCode) {
        super(message);
        this.errorCode = errorCode;
    }

    public ProblemDetail toProblemDetail() {
        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(
            HttpStatus.FORBIDDEN,
            getMessage()
        );
        problemDetail.setTitle("Authorization Failed");
        problemDetail.setProperty("errors", List.of(errorCode));

        return problemDetail;
    }
} 