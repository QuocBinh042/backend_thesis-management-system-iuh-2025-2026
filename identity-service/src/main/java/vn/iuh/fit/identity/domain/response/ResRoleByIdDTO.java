package vn.iuh.fit.identity.domain.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Set;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file ResRoleByIdDTO.java
 * @date 8/24/2025 4:07 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ResRoleByIdDTO {
    private String id;
    private String name;

    private String description;

    private Set<String> permissions;
}
