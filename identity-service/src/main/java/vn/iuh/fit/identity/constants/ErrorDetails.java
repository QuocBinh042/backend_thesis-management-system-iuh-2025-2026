package vn.iuh.fit.identity.constants;


import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import lombok.Getter;
import vn.iuh.fit.identity.utils.ErrorDetailsSerializer;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file ErrorDetails.java
 * @date 5/7/2025 5:58 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */

@JsonSerialize(using = ErrorDetailsSerializer.class)
public enum ErrorDetails {
    API_USER_NOT_FOUND(123, "User not found", "http://example.com/123");
    @Getter
    private Integer errorCode;
    @Getter
    private String errorMessage;
    @Getter
    private String referenceUrl;

    ErrorDetails(Integer errorCode, String errorMessage, String referenceUrl) {
        this.errorCode = errorCode;
        this.errorMessage = errorMessage;
        this.referenceUrl = referenceUrl;
    }
}
