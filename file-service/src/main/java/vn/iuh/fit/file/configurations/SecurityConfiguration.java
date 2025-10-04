package vn.iuh.fit.file.configurations;

import lombok.RequiredArgsConstructor;
import net.devh.boot.grpc.client.inject.GrpcClient;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.core.convert.converter.Converter;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.authentication.ReactiveAuthenticationManager;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.security.oauth2.server.resource.authentication.ReactiveJwtAuthenticationConverterAdapter;
import org.springframework.security.web.server.SecurityWebFilterChain;
import org.springframework.security.web.server.authentication.AuthenticationWebFilter;
import org.springframework.security.web.server.util.matcher.PathPatternParserServerWebExchangeMatcher;
import reactor.core.publisher.Mono;
import vn.iuh.grpc.FetcherUserByIdRequest;
import vn.iuh.grpc.FetcherUserByIdResponse;
import vn.iuh.grpc.StudentServiceGrpc;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.concurrent.CompletableFuture;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file SecurityConfiguration.java
 * @date 5/29/2025 3:29 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City
 *            (IUH). All rights reserved.
 * @since 1.0
 */

@Configuration
@EnableWebFluxSecurity
@RequiredArgsConstructor
public class SecurityConfiguration {
        private final CustomJwtDecoder customJwtDecoder;
        private final CustomAuthenticationEntryPoint customAuthenticationEntryPoint;
        private final CustomAccessDeniedHandler customAccessDeniedHandler;
        @GrpcClient("identity-service")
        private StudentServiceGrpc.StudentServiceFutureStub studentServiceFutureStub;

        @Bean
        @Order(Ordered.HIGHEST_PRECEDENCE)
        public SecurityWebFilterChain springSecurityFilterChain(ServerHttpSecurity http) {
                http

                                .securityMatcher(new PathPatternParserServerWebExchangeMatcher("/api/**"))
                                .authorizeExchange(exchanges -> exchanges
                                                .pathMatchers("/api/v1/file").hasAuthority("DEPARTMENT:MANAGE_STUDENTS")
                                                .anyExchange().permitAll())
                                .oauth2ResourceServer(oauth2 -> oauth2
                                                .jwt(jwt -> jwt
                                                                .jwtDecoder(customJwtDecoder)
                                                                .jwtAuthenticationConverter(
                                                                                jwtAuthenticationConverter())))
                                .exceptionHandling(exceptionHandling -> exceptionHandling
                                                .authenticationEntryPoint(customAuthenticationEntryPoint)
                                                .accessDeniedHandler(customAccessDeniedHandler))
                                .csrf(ServerHttpSecurity.CsrfSpec::disable);

                return http.build();
        }

        @Bean
        @Order(Ordered.HIGHEST_PRECEDENCE + 1)
        public SecurityWebFilterChain actuatorSecurityFilterChain(ServerHttpSecurity http) {
                http
                                .securityMatcher(new PathPatternParserServerWebExchangeMatcher("/actuator/**"))
                                .authorizeExchange(exchanges -> exchanges
                                                .anyExchange().permitAll())
                                .csrf(ServerHttpSecurity.CsrfSpec::disable);

                return http.build();
        }

        public static <T> CompletableFuture<T> toCompletableFuture(
                        com.google.common.util.concurrent.ListenableFuture<T> listenableFuture) {
                CompletableFuture<T> completable = new CompletableFuture<>();
                com.google.common.util.concurrent.Futures.addCallback(
                                listenableFuture,
                                new com.google.common.util.concurrent.FutureCallback<>() {
                                        @Override
                                        public void onSuccess(T result) {
                                                completable.complete(result);
                                        }

                                        @Override
                                        public void onFailure(Throwable t) {
                                                completable.completeExceptionally(t);
                                        }
                                },
                                java.util.concurrent.Executors.newSingleThreadExecutor());
                return completable;
        }

        public Converter<Jwt, Mono<AbstractAuthenticationToken>> jwtAuthenticationConverter() {
                return jwt -> {
                        String sub = jwt.getSubject();
                        if (sub == null || sub.isBlank()) {
                                return Mono.empty();
                        }

                        FetcherUserByIdRequest request = FetcherUserByIdRequest.newBuilder()
                                        .setId(sub)
                                        .build();

                        return Mono.fromFuture(
                                        toCompletableFuture(studentServiceFutureStub.fetcherUserById(request)))
                                        .map(response -> {
                                                Collection<GrantedAuthority> authorities = new ArrayList<>();

                                                response.getRolesList().forEach(
                                                                role -> authorities.add(new SimpleGrantedAuthority(
                                                                                "ROLE_" + role.toUpperCase())));

                                                response.getPermissionsList().forEach(permission -> authorities.add(
                                                                new SimpleGrantedAuthority(permission.toUpperCase())));

                                                return new JwtAuthenticationToken(jwt, authorities, sub);
                                        });
                };
        }
}