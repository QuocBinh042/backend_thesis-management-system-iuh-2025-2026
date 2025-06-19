package vn.iuh.fit.identity.domain.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file RestResponse.java
 * @date 5/28/2025 9:59 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */

@Data
@AllArgsConstructor
@NoArgsConstructor
public class RestResponse<T> {
    private int statusCode;
    private Object message;
    private String error;
    private T data;
}

