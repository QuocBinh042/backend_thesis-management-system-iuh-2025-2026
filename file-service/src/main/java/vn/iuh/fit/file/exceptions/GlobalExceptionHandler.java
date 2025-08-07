package vn.iuh.fit.file.exceptions;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.List;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file GlobalExceptionHandler.java
 * @date 5/29/2025 2:36 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(Exception.class)
    protected ProblemDetail handleDefaultException(Exception ex) {
        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(HttpStatus.INTERNAL_SERVER_ERROR, ex.getMessage());
        problemDetail.setTitle("Internal Server Error");
        problemDetail.setProperty("errors", List.of("UNEXPECTED_ERROR"));
        return problemDetail;
    }

    @ExceptionHandler(IllegalArgumentException.class)
    protected ProblemDetail handleIllegalArgument(IllegalArgumentException ex) {
        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, ex.getMessage());
        problemDetail.setTitle("Invalid Excel Format");
        problemDetail.setProperty("errors", List.of("INVALID_EXCEL_FORMAT"));
        return problemDetail;
    }

}
