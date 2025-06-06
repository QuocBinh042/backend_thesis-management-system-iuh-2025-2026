package vn.iuh.fit.identity.domain.response;

import lombok.*;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file TokenStatusResponseDTO.java
 * @date 6/7/2025 12:30 AM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class TokenStatusResponseDTO {
    private boolean valid;
    private String errorCode;
    private String message;
}
