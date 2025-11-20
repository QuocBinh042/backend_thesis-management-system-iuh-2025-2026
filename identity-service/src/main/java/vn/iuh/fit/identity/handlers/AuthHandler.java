package vn.iuh.fit.identity.handlers;

import java.time.Instant;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpCookie;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseCookie;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Mono;
import vn.iuh.fit.identity.configurations.RequestValidator;
import vn.iuh.fit.identity.domain.request.ReqChangePasswordDTO;
import vn.iuh.fit.identity.domain.request.ReqForgotPasswordSendOtpDTO;
import vn.iuh.fit.identity.domain.request.ReqForgotPasswordVerifyOtpDTO;
import vn.iuh.fit.identity.domain.request.ReqResetPasswordDTO;
import vn.iuh.fit.identity.domain.request.ReqSendActivationOtpDTO;
import vn.iuh.fit.identity.domain.request.ReqSignInDTO;
import vn.iuh.fit.identity.domain.request.ReqVerifyActivationOtpDTO;
import vn.iuh.fit.identity.domain.response.ResChangePasswordDTO;
import vn.iuh.fit.identity.domain.response.ResRolesToPermissionsDTO;
import vn.iuh.fit.identity.repositories.PermissionRepository;
import vn.iuh.fit.identity.services.AccountActivationService;
import vn.iuh.fit.identity.services.AuthService;
import vn.iuh.fit.identity.services.ForgotPasswordService;
import vn.iuh.fit.identity.utils.SecurityUtil;
import org.springframework.web.server.ResponseStatusException;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file AuthHandler.java
 * @date 5/7/2025 5:03 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City
 *            (IUH). All rights reserved.
 * @since 1.0
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class AuthHandler {
        private final RequestValidator validator;
        private final AuthService authService;
        private final AccountActivationService accountActivationService;
        private final PermissionRepository permissionRepository;
        private final ForgotPasswordService forgotPasswordService;
        @Value("${spring.security.authentication.jwt.access-token-validity-in-seconds}")
        private Long accessTokenValidityInSeconds;
        @Value("${spring.security.authentication.jwt.refresh-token-validity-in-seconds}")
        private Long refreshTokenValidityInSeconds;
        private final SecurityUtil securityUtil;
        @Value("${application.cookie.domain:}")
        private String cookieDomain;
        @Value("${application.cookie.secure:true}")
        private boolean cookieSecure;
        @Value("${application.cookie.same-site:Strict}")
        private String cookieSameSite;

        public Mono<ServerResponse> homeController(ServerRequest request) {
                return ServerResponse.ok()
                                .bodyValue("Hello Identity Service Reactive World from Software Development Team!");
        }

        public Mono<ServerResponse> signIn(ServerRequest request) {
                return request.bodyToMono(ReqSignInDTO.class)
                                .flatMap(validator::validate)
                                .flatMap(authService::signIn)
                                .flatMap(resSignInDTO -> {
                                        ResponseCookie refreshToken = buildTokenCookie("refresh_token",
                                                        resSignInDTO.getRefreshToken(), refreshTokenValidityInSeconds);

                                        ResponseCookie accessCookie = buildTokenCookie("access_token",
                                                        resSignInDTO.getAccessToken(), accessTokenValidityInSeconds);
                                        return ServerResponse.ok()
                                                        .cookie(refreshToken)
                                                        .cookie(accessCookie)
                                                        .contentType(MediaType.APPLICATION_JSON)
                                                        .bodyValue(resSignInDTO);
                                })
                                .switchIfEmpty(ServerResponse.status(HttpStatus.BAD_REQUEST).build());
        }

        public Mono<ServerResponse> introspect(ServerRequest request) {
                HttpCookie cookie = request.cookies().getFirst("access_token");
                log.info("Introspecting token from cookie: {}", cookie);
                String token = cookie != null ? cookie.getValue() : null;
                log.info("Token extracted from cookie: {}", token);

                return authService.introspect(token)
                                .flatMap(result -> ServerResponse.ok()
                                                .contentType(MediaType.APPLICATION_JSON)
                                                .bodyValue(Map.of("valid", true,
                                                                "userId", result.getSubject())))
                                .onErrorResume(e -> {
                                        log.warn("Token introspection failed: {}", e.getMessage());
                                        return ServerResponse.status(HttpStatus.UNAUTHORIZED)
                                                        .contentType(MediaType.APPLICATION_JSON)
                                                        .bodyValue(Map.of(
                                                                        "valid", false,
                                                                        "code", 401,
                                                                        "message", e.getMessage()));
                                });
        }

        public Mono<ServerResponse> getAccount(ServerRequest request) {
                return request.principal()
                                .cast(JwtAuthenticationToken.class)
                                .flatMap(token -> {
                                        Jwt jwt = token.getToken();
                                        String username = jwt.getSubject();
                                        Instant expiresAtInstant = jwt.getExpiresAt();
                                        Long expiresAtMillis = expiresAtInstant != null
                                                        ? expiresAtInstant.toEpochMilli()
                                                        : null;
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
                                                return ServerResponse.badRequest()
                                                                .bodyValue("Missing jti or exp in JWT");
                                        }

                                        ResponseCookie accessTokenCookie = buildTokenCookie("access_token", "", 0);
                                        ResponseCookie refreshTokenCookie = buildTokenCookie("refresh_token", "", 0);

                                        return authService.signOut(jti, sub, exp)
                                                        .then(ServerResponse.ok()
                                                                        .cookie(accessTokenCookie)
                                                                        .cookie(refreshTokenCookie)
                                                                        .contentType(MediaType.APPLICATION_JSON)
                                                                        .bodyValue(Map.of("message",
                                                                                        "Signed out successfully")));
                                })
                                .onErrorResume(e -> {
                                        ResponseCookie accessTokenCookie = buildTokenCookie("access_token", "", 0);
                                        ResponseCookie refreshTokenCookie = buildTokenCookie("refresh_token", "", 0);
                                        return ServerResponse.ok()
                                                        .cookie(accessTokenCookie)
                                                        .cookie(refreshTokenCookie)
                                                        .contentType(MediaType.APPLICATION_JSON)
                                                        .bodyValue(Map.of("message", "Signed out successfully"));
                                });
        }

        public Mono<ServerResponse> refreshToken(ServerRequest request) {
                return Mono.justOrEmpty(request.cookies().getFirst("refresh_token"))
                                .map(HttpCookie::getValue)
                                .switchIfEmpty(Mono.error(new RuntimeException("Refresh token not found in cookies")))
                                .flatMap(refreshToken -> {
                                        return securityUtil.checkToken(refreshToken)
                                                        .flatMap(jwt -> {
                                                                if (jwt == null || jwt.getId() == null
                                                                                || jwt.getSubject() == null
                                                                                || jwt.getExpiresAt() == null) {
                                                                        return ServerResponse.badRequest().bodyValue(
                                                                                        "Invalid refresh token payload");
                                                                }

                                                                String jti = jwt.getId();
                                                                String sub = jwt.getSubject();
                                                                Instant exp = jwt.getExpiresAt();
                                                                Instant now = Instant.now();
                                                                // long secondsLeft = exp.getEpochSecond() -
                                                                // now.getEpochSecond();
                                                                //
                                                                // if (secondsLeft > 60) {
                                                                // return ServerResponse.badRequest()
                                                                // .bodyValue("Refresh token vẫn còn hiệu lực, chưa cần
                                                                // làm mới.");
                                                                // }

                                                                return authService.refreshToken(jti, sub, exp)
                                                                                .flatMap(resSignInDTO -> {
                                                                                        ResponseCookie accessCookie = ResponseCookie
                                                                                                        .from("access_token",
                                                                                                                        resSignInDTO.getAccessToken())
                                                                                                        .httpOnly(true)
                                                                                                        .path("/")
                                                                                                        .secure(false)
                                                                                                        .maxAge(accessTokenValidityInSeconds)
                                                                                                        .build();

                                                                                        ResponseCookie refreshCookie = ResponseCookie
                                                                                                        .from("refresh_token",
                                                                                                                        resSignInDTO.getRefreshToken())
                                                                                                        .httpOnly(true)
                                                                                                        .path("/")
                                                                                                        .secure(false)
                                                                                                        .maxAge(refreshTokenValidityInSeconds)
                                                                                                        .build();

                                                                                        return ServerResponse.ok()
                                                                                                        .cookie(accessCookie)
                                                                                                        .cookie(refreshCookie)
                                                                                                        .contentType(MediaType.APPLICATION_JSON)
                                                                                                        .bodyValue(resSignInDTO);
                                                                                });
                                                        });
                                });
        }

        public Mono<ServerResponse> getRolesToPermissions(ServerRequest request) {
                return ServerResponse.ok()
                                .contentType(MediaType.APPLICATION_JSON)
                                .body(authService.getRolesToPermissions(), ResRolesToPermissionsDTO.class);
        }

        public Mono<ServerResponse> sendActivationOtp(ServerRequest request) {
                return request.bodyToMono(ReqSendActivationOtpDTO.class)
                                .flatMap(validator::validate)
                                .flatMap(payload -> accountActivationService.sendActivationOtp(payload.getIdentifier()))
                                .flatMap(res -> ServerResponse.ok()
                                                .contentType(MediaType.APPLICATION_JSON)
                                                .bodyValue(res))
                                .onErrorResume(ResponseStatusException.class, this::handleResponseStatusException);
        }

        public Mono<ServerResponse> verifyActivationOtp(ServerRequest request) {
                return request.bodyToMono(ReqVerifyActivationOtpDTO.class)
                                .flatMap(validator::validate)
                                .flatMap(payload -> accountActivationService.verifyActivationOtp(
                                                payload.getIdentifier(), payload.getOtp()))
                                .flatMap(res -> ServerResponse.ok()
                                                .contentType(MediaType.APPLICATION_JSON)
                                                .bodyValue(res))
                                .onErrorResume(ResponseStatusException.class, this::handleResponseStatusException);
        }

        public Mono<ServerResponse> sendForgotPasswordOtp(ServerRequest request) {
                return request.bodyToMono(ReqForgotPasswordSendOtpDTO.class)
                                .flatMap(validator::validate)
                                .flatMap(dto -> forgotPasswordService.sendOtp(dto.getEmail()))
                                .flatMap(res -> ServerResponse.ok()
                                                .contentType(MediaType.APPLICATION_JSON)
                                                .bodyValue(res))
                                .onErrorResume(ResponseStatusException.class, this::handleResponseStatusException);
        }

        public Mono<ServerResponse> verifyForgotPasswordOtp(ServerRequest request) {
                return request.bodyToMono(ReqForgotPasswordVerifyOtpDTO.class)
                                .flatMap(validator::validate)
                                .flatMap(dto -> forgotPasswordService.verifyOtp(dto.getEmail(), dto.getOtp()))
                                .flatMap(res -> ServerResponse.ok()
                                                .contentType(MediaType.APPLICATION_JSON)
                                                .bodyValue(res))
                                .onErrorResume(ResponseStatusException.class, this::handleResponseStatusException);
        }

        public Mono<ServerResponse> resetPassword(ServerRequest request) {
                return request.bodyToMono(ReqResetPasswordDTO.class)
                                .flatMap(validator::validate)
                                .flatMap(dto -> forgotPasswordService.resetPassword(dto.getEmail(), dto.getNewPassword()))
                                .flatMap(res -> ServerResponse.ok()
                                                .contentType(MediaType.APPLICATION_JSON)
                                                .bodyValue(res))
                                .onErrorResume(ResponseStatusException.class, this::handleResponseStatusException);
        }

        public Mono<ServerResponse> getResendCooldown(ServerRequest request) {
                String email = request.queryParam("email").orElse("");
                if (email.isEmpty()) {
                        return ServerResponse.badRequest()
                                        .contentType(MediaType.APPLICATION_JSON)
                                        .bodyValue(Map.of("message", "Email parameter is required"));
                }
                return forgotPasswordService.getResendCooldown(email)
                                .flatMap(res -> ServerResponse.ok()
                                                .contentType(MediaType.APPLICATION_JSON)
                                                .bodyValue(res))
                                .onErrorResume(ResponseStatusException.class, this::handleResponseStatusException);
        }

        public Mono<ServerResponse> checkVerifiedStatus(ServerRequest request) {
                String email = request.queryParam("email").orElse("");
                if (email.isEmpty()) {
                        return ServerResponse.badRequest()
                                        .contentType(MediaType.APPLICATION_JSON)
                                        .bodyValue(Map.of("message", "Email parameter is required"));
                }
                return forgotPasswordService.checkVerifiedStatus(email)
                                .flatMap(res -> ServerResponse.ok()
                                                .contentType(MediaType.APPLICATION_JSON)
                                                .bodyValue(res))
                                .onErrorResume(ResponseStatusException.class, this::handleResponseStatusException);
        }

        public Mono<ServerResponse> changePassword(ServerRequest request) {
                return request.principal()
                                .cast(JwtAuthenticationToken.class)
                                .flatMap(token -> {
                                        Jwt jwt = token.getToken();
                                        String userId = jwt.getSubject();
                                        
                                        return request.bodyToMono(ReqChangePasswordDTO.class)
                                                        .flatMap(validator::validate)
                                                        .flatMap(dto -> authService.changePassword(
                                                                        userId,
                                                                        dto.getCurrentPassword(),
                                                                        dto.getNewPassword()))
                                                        .flatMap(res -> ServerResponse.ok()
                                                                        .contentType(MediaType.APPLICATION_JSON)
                                                                        .bodyValue(res))
                                                        .onErrorResume(ResponseStatusException.class, this::handleResponseStatusException);
                                });
        }

        private Mono<ServerResponse> handleResponseStatusException(ResponseStatusException exception) {
                return ServerResponse.status(exception.getStatusCode())
                                .contentType(MediaType.APPLICATION_JSON)
                                .bodyValue(Map.of(
                                                "message", exception.getReason(),
                                                "status", exception.getStatusCode().value()));
        }

        private ResponseCookie buildTokenCookie(String name, String value, long maxAgeInSeconds) {
                ResponseCookie.ResponseCookieBuilder builder = ResponseCookie.from(name, value)
                                .httpOnly(true)
                                .secure(cookieSecure)
                                .sameSite(cookieSameSite)
                                .path("/")
                                .maxAge(maxAgeInSeconds);

                if (StringUtils.hasText(cookieDomain)) {
                        builder.domain(cookieDomain);
                }
                return builder.build();
        }
}
