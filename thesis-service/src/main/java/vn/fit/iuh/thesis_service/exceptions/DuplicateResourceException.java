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

    public DuplicateResourceException(String message) {
        super(message);
        this.resourceName = null;
        this.fieldName = null;
        this.fieldValue = null;
    }

    public DuplicateResourceException(String resourceName, String fieldName, Object fieldValue) {
        super(String.format("%s already exists with %s: '%s'", resourceName, fieldName, fieldValue));
        this.resourceName = resourceName;
        this.fieldName = fieldName;
        this.fieldValue = fieldValue;
    }

    public ProblemDetail toProblemDetail() {
        String detailMessage;
        if (resourceName != null && fieldName != null && fieldValue != null) {
            detailMessage = String.format("%s already exists with %s: '%s'", resourceName, fieldName, fieldValue);
        } else {
            detailMessage = getMessage();
        }

        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, detailMessage);
        problemDetail.setTitle("Resource Already Exists");
        problemDetail.setProperty("errors", List.of("DUPLICATE_RESOURCE"));
        if (resourceName != null) problemDetail.setProperty("resourceName", resourceName);
        if (fieldName != null) problemDetail.setProperty("fieldName", fieldName);
        if (fieldValue != null) problemDetail.setProperty("fieldValue", fieldValue);

        return problemDetail;
    }
}
