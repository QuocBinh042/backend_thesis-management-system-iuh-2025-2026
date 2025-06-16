package vn.iuh.fit.file.configurations;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.core.context.ReactiveSecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.reactive.function.client.ClientRequest;
import org.springframework.web.reactive.function.client.ExchangeFilterFunction;
import org.springframework.web.reactive.function.client.WebClient;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file WebClientConfig.java
 * @date 6/15/2025 5:14 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */

@Configuration
public class WebClientConfig {
    @Bean
    public WebClient webClient() {
        return WebClient.builder()
                .filter(authorizationFilter())
                .build();
    }
    private ExchangeFilterFunction authorizationFilter() {
        return (request, next) -> ReactiveSecurityContextHolder.getContext()
                .map(ctx -> (JwtAuthenticationToken) ctx.getAuthentication())
                .map(auth -> auth.getToken().getTokenValue())
                .flatMap(token -> {
                    return next.exchange(
                            ClientRequest.from(request)
                                    .headers(headers -> headers.setBearerAuth(token))
                                    .build()
                    );
                });
    }
}

