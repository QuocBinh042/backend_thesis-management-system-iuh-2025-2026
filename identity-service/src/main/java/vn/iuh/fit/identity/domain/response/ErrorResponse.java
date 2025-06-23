package vn.iuh.fit.identity.domain.response;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file ErrorResponse.java
 * @date 6/4/2025 1:07 AM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Getter
@Setter
@Builder
public class ErrorResponse {
    private int status;
    private String title;
    private List<ErrorDetail> errors;

    @Getter
    @Setter
    @Builder
    public static class ErrorDetail {
        private String username;
        private String field;
        private String message;
    }
}
