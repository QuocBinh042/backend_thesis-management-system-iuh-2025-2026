package vn.fit.iuh.thesis_service.exceptions;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;

import java.util.List;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file DuplicateResourceException.java
 * @date 6/14/2025 10:11 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
public class DuplicateResourceException extends RuntimeException {
    private final String resourceName;
    private final String fieldName;
    private final Object fieldValue;

    public DuplicateResourceException(String resourceName, String fieldName, Object fieldValue) {
        super(String.format("%s already exists with %s: '%s'", resourceName, fieldName, fieldValue));
        this.resourceName = resourceName;
        this.fieldName = fieldName;
        this.fieldValue = fieldValue;
    }

    public ProblemDetail toProblemDetail() {
        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(
            HttpStatus.CONFLICT,
            String.format("%s already exists with %s: '%s'", resourceName, fieldName, fieldValue)
        );
        problemDetail.setTitle("Resource Already Exists");
        problemDetail.setProperty("errors", List.of("DUPLICATE_RESOURCE"));
        problemDetail.setProperty("resourceName", resourceName);
        problemDetail.setProperty("fieldName", fieldName);
        problemDetail.setProperty("fieldValue", fieldValue);

        return problemDetail;
    }
} 