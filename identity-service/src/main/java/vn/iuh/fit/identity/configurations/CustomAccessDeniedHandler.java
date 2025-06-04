package vn.iuh.fit.identity.configurations;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.web.server.authorization.ServerAccessDeniedHandler;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;
import vn.iuh.fit.identity.domain.response.RestResponse;

import java.net.URI;
import java.time.Instant;
import java.util.Map;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file CustomAccessDeniedHandler.java
 * @date 6/4/2025 10:43 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */

@Component
@RequiredArgsConstructor
public class CustomAccessDeniedHandler implements ServerAccessDeniedHandler {
    private final ObjectMapper objectMapper;

    @Override
    public Mono<Void> handle(ServerWebExchange exchange, AccessDeniedException denied) {
        ProblemDetail problemDetail = ProblemDetail.forStatus(HttpStatus.FORBIDDEN);
        problemDetail.setTitle("Access Denied");
        problemDetail.setDetail("You do not have permission to access this resource.");
        problemDetail.setType(URI.create("https://example.com/errors/access-denied"));
        problemDetail.setProperty("timestamp", Instant.now());
        problemDetail.setProperty("errors", Map.of(
                "code", "ACCESS_DENIED",
                "message", "Your role does not have the required authority."
        ));

        byte[] bytes;
        try {
            bytes = objectMapper.writeValueAsBytes(problemDetail);
        } catch (Exception e) {
            bytes = ("{\"title\": \"Access Denied\",\"detail\": \"Could not serialize error response\"}")
                    .getBytes();
        }

        var response = exchange.getResponse();
        response.setStatusCode(HttpStatus.FORBIDDEN);
        response.getHeaders().setContentType(MediaType.valueOf("application/problem+json"));
        return response.writeWith(Mono.just(response.bufferFactory().wrap(bytes)));
    }
}
