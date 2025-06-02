package vn.iuh.fit.identity.handlers;

import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;
import reactor.core.publisher.Mono;
import vn.iuh.fit.identity.repositories.UserRepository;
import vn.iuh.fit.identity.services.FileGrpcClientService;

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
public class AuthHandler {
    private final UserRepository userRepository;
    private final FileGrpcClientService grpcClientService;
    private final static Logger logger = LoggerFactory.getLogger(AuthHandler.class);


    public Mono<ServerResponse> homeController(ServerRequest request) {
        return ServerResponse.ok().bodyValue("Hello Identity Service Reactive World");
    }

    public Mono<ServerResponse> sendTextToFileService(ServerRequest request) {
        String message = request.queryParam("message").orElse("No message");
        logger.info("Received message: {}", message);

        String result = grpcClientService.sendTextToFileService(message);
        logger.info("Response from file service: {}", result);
        return ServerResponse.ok().bodyValue(result);
    }
}
