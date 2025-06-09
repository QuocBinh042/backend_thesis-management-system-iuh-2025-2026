package vn.iuh.fit.api_gateway.dtos;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.*;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file ApiResponse.java
 * @date 6/4/2025 4:53 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ApiResponse<T> {
    @Builder.Default
    private int status = 1000;

    private String message;
    private T result;
}

