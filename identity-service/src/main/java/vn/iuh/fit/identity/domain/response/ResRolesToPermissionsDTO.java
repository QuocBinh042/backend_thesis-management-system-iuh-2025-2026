package vn.iuh.fit.identity.domain.response;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Map;
import java.util.Set;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file RolesToPermissionsDTO.java
 * @date 6/9/2025 12:22 AM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class ResRolesToPermissionsDTO {
    private Map<String, Set<String>> modules;
    private Set<String> roles;
}
