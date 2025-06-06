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
import vn.iuh.fit.identity.services.AuthService;
import vn.iuh.fit.identity.services.grpc.FileGrpcClientService;

import java.time.Instant;
import java.util.Map;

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
    @Value("${spring.security.authentication.jwt.access-token-validity-in-seconds}")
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

        return authService.introspect(token)
                .flatMap(result -> ServerResponse.ok()
                        .contentType(MediaType.APPLICATION_JSON)
                        .bodyValue(Map.of("valid", true)))
                .onErrorResume(e -> {
                    log.warn("Token introspection failed: {}", e.getMessage());
                    return ServerResponse.status(HttpStatus.UNAUTHORIZED)
                            .contentType(MediaType.APPLICATION_JSON)
                            .bodyValue(Map.of(
                                    "valid", false,
                                    "code", 401,
                                    "message", e.getMessage()
                            ));
                });
    }

    public Mono<ServerResponse> getAccount(ServerRequest request) {
        return request.principal()
                .cast(JwtAuthenticationToken.class)
                .flatMap(token -> {
                    Jwt jwt = token.getToken();
                    String username = jwt.getSubject();
                    Instant expiresAtInstant = jwt.getExpiresAt();
                    Long expiresAtMillis = expiresAtInstant != null ? expiresAtInstant.toEpochMilli() : null;
                    return authService.getAccount(username)
                            .map(dto -> {
                                dto.setExpiresAt(expiresAtMillis);
                                return dto;
                            })
                            .flatMap(dto -> ServerResponse.ok().bodyValue(dto))
                            .switchIfEmpty(ServerResponse.notFound().build());
                });
    }

    public Mono<ServerResponse> signOut(ServerRequest request) {
        return request.principal()
                .cast(JwtAuthenticationToken.class)
                .flatMap(token -> {
                    Jwt jwt = token.getToken();
                    String jti = jwt.getId();
                    String sub = jwt.getSubject();
                    Instant exp = jwt.getExpiresAt();

                    if (jti == null || exp == null) {
                        return ServerResponse.badRequest().bodyValue("Missing jti or exp in JWT");
                    }

                    return authService.signOut(jti, sub, exp)
                            .then(ServerResponse.ok()
                                    .cookie(ResponseCookie.from("session_token", "")
                                            .httpOnly(true)
                                            .secure(false)
                                            .path("/")
                                            .maxAge(0)
                                            .build())
                                    .contentType(MediaType.APPLICATION_JSON)
                                    .bodyValue(Map.of("message", "Signed out successfully")));
                });
    }

    public Mono<ServerResponse> refreshToken(ServerRequest request) {
        return request.principal()
                .cast(JwtAuthenticationToken.class)
                .flatMap(access_token -> {
                    Jwt jwt = access_token.getToken();
                    String jti = jwt.getId();
                    String sub = jwt.getSubject();
                    Instant exp = jwt.getExpiresAt();

                    if (jti == null || exp == null) {
                        return ServerResponse.badRequest().bodyValue("Missing jti or exp in JWT");
                    }

                    Instant now = Instant.now();
                    long secondsLeft = exp.getEpochSecond() - now.getEpochSecond();

                    if (secondsLeft > 60) {
                        return ServerResponse.badRequest()
                                .bodyValue("Token vẫn còn hiệu lực, chưa cần làm mới.");
                    }

                    return authService.refreshToken(jti, sub, exp)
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
                            });
                });
    }


}