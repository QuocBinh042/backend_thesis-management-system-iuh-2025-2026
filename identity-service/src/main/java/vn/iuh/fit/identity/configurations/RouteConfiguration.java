package vn.iuh.fit.identity.configurations;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.server.RouterFunction;
import org.springframework.web.reactive.function.server.RouterFunctions;
import org.springframework.web.reactive.function.server.ServerResponse;
import vn.iuh.fit.identity.handlers.AuthHandler;

import static org.springframework.web.reactive.function.server.RequestPredicates.GET;
import static org.springframework.web.reactive.function.server.RequestPredicates.path;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file RouteConfiguration.java
 * @date 5/7/2025 5:21 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */

@Configuration
@RequiredArgsConstructor
public class RouteConfiguration {
    private final AuthHandler authHandler;

    @Bean
    public RouterFunction<ServerResponse> userRoutes() {
        return RouterFunctions.nest(
                path("/api/v1/auth"),
                RouterFunctions
                        .route(GET("/send-text-to-file-service"), authHandler::sendTextToFileService)
                        .andRoute(GET(""), authHandler::homeController)
        );
    }

}
