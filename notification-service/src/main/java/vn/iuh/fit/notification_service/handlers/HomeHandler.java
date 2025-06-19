package vn.iuh.fit.notification_service.handlers;

import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;
import reactor.core.publisher.Mono;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file HomeHandler.java
 * @date 5/30/2025 2:40 AM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Component
@RequiredArgsConstructor
public class HomeHandler {
    private final static Logger logger = LoggerFactory.getLogger(HomeHandler.class);

    public Mono<ServerResponse> getHome(ServerRequest request) {
        logger.info("Handling request for home page");
        return ServerResponse.ok()
                .bodyValue("Welcome to the Notification Service")
                .doOnSuccess(response -> logger.info("Successfully handled request for home page"))
                .doOnError(error -> logger.error("Error handling request for home page", error));
    }
}
