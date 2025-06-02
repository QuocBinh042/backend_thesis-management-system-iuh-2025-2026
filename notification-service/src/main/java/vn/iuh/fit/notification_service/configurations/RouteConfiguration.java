package vn.iuh.fit.notification_service.configurations;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.server.RouterFunction;
import org.springframework.web.reactive.function.server.RouterFunctions;
import org.springframework.web.reactive.function.server.ServerResponse;
import vn.iuh.fit.notification_service.handlers.HomeHandler;

import static org.springframework.web.reactive.function.server.RequestPredicates.GET;
import static org.springframework.web.reactive.function.server.RequestPredicates.path;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file RouteConfiguration.java
 * @date 5/30/2025 2:39 AM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */

@Configuration
@RequiredArgsConstructor
public class RouteConfiguration {
    private final HomeHandler homeHandler;
    @Bean
    public RouterFunction<ServerResponse> userRoutes() {
        return RouterFunctions.nest(
                path("/api/v1/notification"),
                RouterFunctions
                        .route(GET(""), homeHandler::getHome)
        );
    }

}
