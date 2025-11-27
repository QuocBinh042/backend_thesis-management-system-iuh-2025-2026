package vn.iuh.fit.api_gateway.configurations;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;
import reactor.util.function.Tuple2;
import reactor.util.function.Tuples;
import vn.iuh.fit.api_gateway.dtos.ApiResponse;

import java.util.Arrays;
import java.util.Map;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file CustomGlobalFilter.java
 * @date 6/7/2025
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City
 *            (IUH). All rights reserved.
 * @since 1.0
 */
@Component
@Slf4j
@RequiredArgsConstructor
public class CustomGlobalFilter implements GlobalFilter, Ordered {
    private final ObjectMapper objectMapper;
    private final WebClient.Builder webClientBuilder;
    @Value("${auth.introspect-url}")
    private String introspectUrl;
    private final String[] publicEndpoints = {
            "/api/v1/auth/signIn",
            "/api/v1/auth/refresh",
            "/api/v1/auth/forgot-password.*",
            "/api/v1/auth/introspect",
            "/api/v1/auth/roles-to-permissions",
            "/api/v1/document-types.*",
            "/api/v1/kafka-test.*"
    };

    /**
     * Process the Web request and (optionally) delegate to the next
     * {@code GatewayFilter}
     * through the given {@link GatewayFilterChain}.
     *
     * @param exchange the current server exchange
     * @param chain    provides a way to delegate to the next filter
     * @return {@code Mono<Void>} to indicate when request processing is complete
     */
    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        String path = exchange.getRequest().getURI().getPath();
        log.info("Request path: {}", path);

        if (isPublicEndpoint(path)) {
            log.info("Public endpoint, bypassing token check");
            return chain.filter(exchange);
        }

        String token = exchange.getRequest().getCookies().getFirst("access_token") != null
                ? exchange.getRequest().getCookies().getFirst("access_token").getValue()
                : null;
        log.info("Token from cookie: {}", token);

        if (token == null || token.isEmpty()) {
            log.warn("No access_token found in cookies");
            return unauthorized(exchange.getResponse());
        }

        return checkToken(token)
                .flatMap(result -> {
                    Boolean isValid = result.getT1();
                    String userId = result.getT2();

                    if (!isValid) {
                        log.warn("Invalid token");
                        return unauthorized(exchange.getResponse());
                    }

                    log.info("Token is valid, userId = {}", userId);

                    ServerWebExchange modifiedExchange = exchange.mutate()
                            .request(exchange.getRequest().mutate()
                                    .header("Authorization", "Bearer " + token)
                                    .header("X-User-Id", userId)
                                    .build())
                            .build();

                    return chain.filter(modifiedExchange);
                });
    }

    /**
     * Gửi token đến Identity Service để kiểm tra tính hợp lệ.
     *
     * @param token JWT từ cookie
     * @return Mono<Boolean> trả về true nếu token hợp lệ, false nếu không
     */
    private Mono<Tuple2<Boolean, String>> checkToken(String token) {
        log.info("Sending token to introspect: {}", token);
        return webClientBuilder.build()
                .post()
                .uri(introspectUrl)
                .contentType(MediaType.APPLICATION_JSON)
                .cookie("access_token", token)
                .retrieve()
                .bodyToMono(new ParameterizedTypeReference<Map<String, Object>>() {
                })
                .map(responseMap -> {
                    log.info("Introspect response map: {}", responseMap);
                    Boolean valid = Boolean.TRUE.equals(responseMap.get("valid"));
                    String userId = (String) responseMap.getOrDefault("userId", "anonymous");
                    return Tuples.of(valid, userId);
                })
                .onErrorResume(e -> {
                    log.error("Error during token validation: {}", e.getMessage());
                    return Mono.just(Tuples.of(false, "anonymous"));
                });
    }

    /**
     * Kiểm tra xem request path có thuộc public endpoints hay không.
     *
     * @param path Đường dẫn của request
     * @return true nếu là public endpoint, false nếu không
     */
    private boolean isPublicEndpoint(String path) {
        return Arrays.stream(publicEndpoints)
                .anyMatch(s -> path.matches(s));
    }

    /**
     * Trả về thứ tự ưu tiên của filter.
     *
     * @return -1 để đảm bảo filter này chạy sớm
     */
    @Override
    public int getOrder() {
        return -1;
    }

    /**
     * Trả về phản hồi 401 Unauthorized khi xác thực thất bại.
     *
     * @param response ServerHttpResponse
     * @return Mono<Void> với phản hồi JSON
     */
    private Mono<Void> unauthorized(ServerHttpResponse response) {
        ApiResponse<?> apiResponse = ApiResponse.builder()
                .status(HttpStatus.UNAUTHORIZED.value())
                .message("Unauthenticated")
                .build();

        String body;
        try {
            body = objectMapper.writeValueAsString(apiResponse);
        } catch (JsonProcessingException e) {
            log.error("Error serializing unauthorized response: {}", e.getMessage());
            throw new RuntimeException("Error serializing unauthorized response", e);
        }

        response.setStatusCode(HttpStatus.UNAUTHORIZED);
        response.getHeaders().add("Content-Type", MediaType.APPLICATION_JSON_VALUE);

        return response.writeWith(
                Mono.just(response.bufferFactory().wrap(body.getBytes())));
    }
}