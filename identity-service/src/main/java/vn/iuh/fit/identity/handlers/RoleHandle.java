package vn.iuh.fit.identity.handlers;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.http.MediaType;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;
import reactor.core.publisher.Mono;
import vn.iuh.fit.identity.domain.request.ReqAssignRolePermisisonDTO;
import vn.iuh.fit.identity.domain.request.ReqSignInDTO;
import vn.iuh.fit.identity.domain.response.ResRoleDTO;
import vn.iuh.fit.identity.services.RoleService;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file RoleHandle.java
 * @date 6/11/2025 9:32 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class RoleHandle {
    private final RoleService roleService;

    public Mono<ServerResponse> assignPermissions(ServerRequest request) {
        return request.bodyToFlux(ReqAssignRolePermisisonDTO.class)
                .collectList()
                .flatMap(roleService::handleAssignableRoles)
                .flatMap(result -> ServerResponse.ok().bodyValue(result));
    }

    public Mono<ServerResponse> finById(ServerRequest request) {
        String roleId = request.pathVariable("id");
        return roleService.findById(roleId)
                .flatMap(role -> ServerResponse.ok().bodyValue(role))
                .switchIfEmpty(ServerResponse.notFound().build());
    }

    public Mono<ServerResponse> getAllRoles(ServerRequest request) {
        return ServerResponse.ok()
                .contentType(MediaType.APPLICATION_JSON)
                .body(roleService.findAll(), ResRoleDTO.class);
    }

}
