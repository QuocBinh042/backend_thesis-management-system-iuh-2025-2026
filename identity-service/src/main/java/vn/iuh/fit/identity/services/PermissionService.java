package vn.iuh.fit.identity.services;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import vn.iuh.fit.identity.domain.Permission;
import vn.iuh.fit.identity.domain.response.ResGetAllPermissionAndRoleDTO;
import vn.iuh.fit.identity.domain.response.ResGetAllPermissionsDTO;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file PermissionService.java
 * @date 6/11/2025 2:20 AM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */

public interface PermissionService {
    Flux<ResGetAllPermissionsDTO> getAllPermissions();

    Mono<ResGetAllPermissionAndRoleDTO> getAllPermissionsAndRoles();
}
