package vn.iuh.fit.identity.handlers;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;
import reactor.core.publisher.Mono;
import vn.iuh.fit.identity.configurations.RequestValidator;
import vn.iuh.fit.identity.domain.request.ReqSignInDTO;
import vn.iuh.fit.identity.services.AuthService;
import vn.iuh.fit.identity.services.grpc.FileGrpcClientService;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file AuthHandler.java
 * @date 5/7/2025 5:03 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class AuthHandler {
    private final FileGrpcClientService grpcClientService;
    private final RequestValidator validator;
    private final AuthService authService;

    public Mono<ServerResponse> homeController(ServerRequest request) {
        return ServerResponse.ok().bodyValue("Hello Identity Service Reactive World from IUH Software Development Team!");
    }

    public Mono<ServerResponse> sendTextToFileService(ServerRequest request) {
        String message = request.queryParam("message").orElse("No message");
        log.info("Received message: {}", message);

        String result = grpcClientService.sendTextToFileService(message);
        log.info("Response from file service: {}", result);
        return ServerResponse.ok().bodyValue(result);
    }

    public Mono<ServerResponse> signIn(ServerRequest request) {

        return request.bodyToMono(ReqSignInDTO.class)
                .flatMap(validator::validate)
                .flatMap(authService::signIn)
                .flatMap(resSignInDTO -> ServerResponse.ok()
                        .bodyValue(resSignInDTO));
    }

    public Mono<ServerResponse> introspect(ServerRequest request) {
        String token = request.headers().firstHeader("Authorization");
        log.info("Received introspection request with token: {}", token);

        return authService.introspect(token)
                .flatMap(resIntrospectDTO -> {
                    return ServerResponse.ok()
                            .contentType(MediaType.APPLICATION_JSON)
                            .bodyValue(true);
                })
                .switchIfEmpty(ServerResponse.ok()
                        .contentType(MediaType.APPLICATION_JSON)
                        .bodyValue(false));
    }

}
