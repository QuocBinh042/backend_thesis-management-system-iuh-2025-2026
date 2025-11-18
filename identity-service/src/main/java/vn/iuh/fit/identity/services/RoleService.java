package vn.iuh.fit.identity.services;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import vn.iuh.fit.identity.domain.request.ReqAssignRolePermisisonDTO;
import vn.iuh.fit.identity.domain.response.ResAssignRolePermisisonDTO;
import vn.iuh.fit.identity.domain.response.ResRoleByIdDTO;
import vn.iuh.fit.identity.domain.response.ResRoleDTO;

import java.util.List;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file RoleService.java
 * @date 6/11/2025 9:42 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */

public interface RoleService {
    Mono<Boolean> handleAssignableRoles(List<ReqAssignRolePermisisonDTO> reqAssignRolePermisisonDTO);

    Mono<ResRoleByIdDTO> findById(String roleId);

    Flux<ResRoleDTO> findAll();
}
