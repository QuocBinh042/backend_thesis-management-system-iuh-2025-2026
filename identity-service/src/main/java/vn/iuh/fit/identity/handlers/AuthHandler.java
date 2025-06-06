package vn.iuh.fit.identity.handlers;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseCookie;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;
import reactor.core.publisher.Mono;
import vn.iuh.fit.identity.configurations.RequestValidator;
import vn.iuh.fit.identity.domain.request.ReqSignInDTO;
import vn.iuh.fit.identity.domain.response.ResAccountDTO;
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
    @Value("${spring.security.authentication.jwt.refresh-token-validity-in-seconds}")
    private Long token;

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
                .flatMap(resSignInDTO -> {
                    ResponseCookie cookie = ResponseCookie.from("session_token", resSignInDTO.getToken())
                            .httpOnly(true)
                            .path("/")
                            .secure(false)
                            .maxAge(token)
                            .build();

                    return ServerResponse.ok()
                            .cookie(cookie)
                            .contentType(MediaType.APPLICATION_JSON)
                            .bodyValue(resSignInDTO);
                })
                .switchIfEmpty(ServerResponse.status(HttpStatus.BAD_REQUEST).build());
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

    public Mono<ServerResponse> getAccount(ServerRequest request) {
        return request.principal()
                .cast(JwtAuthenticationToken.class)
                .flatMap(token -> {
                    Jwt jwt = token.getToken();
                    String username = jwt.getSubject();
                    return authService.getAccount(username)
                            .flatMap(dto -> ServerResponse.ok().bodyValue(dto))
                            .switchIfEmpty(ServerResponse.notFound().build());
                });
    }


}