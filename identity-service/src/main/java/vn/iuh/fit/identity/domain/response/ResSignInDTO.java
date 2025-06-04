package vn.iuh.fit.identity.domain.response;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file ResSignInDTO.java
 * @date 6/3/2025 10:29 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */

@Getter
@Setter
@Builder
public class ResSignInDTO {
    private String username;
    private String token;
}
