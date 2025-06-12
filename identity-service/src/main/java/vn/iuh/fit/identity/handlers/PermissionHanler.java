package vn.iuh.fit.identity.handlers;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;
import reactor.core.publisher.Mono;
import vn.iuh.fit.identity.domain.response.ResGetAllPermissionAndRoleDTO;
import vn.iuh.fit.identity.domain.response.ResGetAllPermissionsDTO;
import vn.iuh.fit.identity.repositories.PermissionRepository;
import vn.iuh.fit.identity.services.PermissionService;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file PermissionHanler.java
 * @date 6/11/2025 2:18 AM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */

@Component
@RequiredArgsConstructor
@Slf4j
public class PermissionHanler {
    private final PermissionService permissionService;

    public Mono<ServerResponse> getPermissions(ServerRequest request) {
        return ServerResponse.ok()
                .contentType(MediaType.APPLICATION_JSON)
                .body(permissionService.getAllPermissions(), ResGetAllPermissionsDTO.class);
    }

    public Mono<ServerResponse> getAllPermissionsAndRoles(ServerRequest request) {
        return permissionService.getAllPermissionsAndRoles()
                .flatMap(dto -> ServerResponse.ok()
                        .contentType(MediaType.APPLICATION_JSON)
                        .bodyValue(dto))
                .onErrorResume(e -> ServerResponse.status(HttpStatus.INTERNAL_SERVER_ERROR)
                        .bodyValue("Error retrieving permissions and roles: " + e.getMessage()));
    }

}
