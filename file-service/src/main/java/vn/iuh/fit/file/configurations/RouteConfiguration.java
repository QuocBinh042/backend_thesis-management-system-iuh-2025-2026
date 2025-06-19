package vn.iuh.fit.file.configurations;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.server.RouterFunction;
import org.springframework.web.reactive.function.server.RouterFunctions;
import org.springframework.web.reactive.function.server.ServerResponse;
import vn.iuh.fit.file.handlers.FileHandler;

import static org.springframework.web.reactive.function.server.RequestPredicates.*;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file RouteConfiguration.java
 * @date 5/29/2025 3:29 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */

@Configuration
@RequiredArgsConstructor
public class RouteConfiguration {
    private final FileHandler fileHandler;

    @Bean
    public RouterFunction<ServerResponse> userRoutes() {
        return RouterFunctions.nest(
                path("/api/v1/file"),
                RouterFunctions
                        .route(GET(""), fileHandler::sayHello)
                        .andRoute(POST("/media/upload"), fileHandler::putObject)
                        .andRoute(GET("/media/download"), fileHandler::download));
    }
}
