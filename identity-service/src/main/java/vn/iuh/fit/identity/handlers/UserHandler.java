package vn.iuh.fit.identity.handlers;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import vn.iuh.fit.identity.configurations.RequestValidator;
import vn.iuh.fit.identity.domain.request.ReqCreateUserDto;
import vn.iuh.fit.identity.domain.request.ReqSaveStudentsDTO;
import vn.iuh.fit.identity.services.UserService;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file UserHandler.java
 * @date 6/4/2025 2:10 AM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */

@Component
@RequiredArgsConstructor
public class UserHandler {
    private final UserService userService;
    private final RequestValidator validator;

    public Mono<ServerResponse> saveStudent(ServerRequest request) {
        return request.bodyToFlux(ReqCreateUserDto.class)
                .collectList()
                .flatMap(users -> Flux.fromIterable(users)
                        .flatMap(validator::validate)
                        .flatMap(userService::saveStudent)
                        .collectList()
                        .flatMap(savedUsers -> ServerResponse.ok().bodyValue(savedUsers)));
    }

    public Mono<ServerResponse> saveStudents(ServerRequest request) {
        return request.bodyToFlux(ReqSaveStudentsDTO.class)
                .collectList()
                .flatMap(userService::saveStudents)
                .flatMap(savedUsers -> ServerResponse.ok().bodyValue(savedUsers));
    }
}
