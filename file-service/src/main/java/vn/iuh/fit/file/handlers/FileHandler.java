package vn.iuh.fit.file.handlers;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;
import reactor.core.publisher.Mono;
import vn.iuh.fit.file.domain.File;
import vn.iuh.fit.file.repositories.FileRepository;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file FileHandler.java
 * @date 5/29/2025 3:31 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */

@Component
@RequiredArgsConstructor
public class FileHandler {
    private final FileRepository fileRepository;
    public Mono<ServerResponse> sayHello(ServerRequest request) {
        return ServerResponse.ok().bodyValue("Hello File Service Reactive World");
    }
    public Mono<ServerResponse> saveFile(ServerRequest request) {
        File file = new File();
        file.setName("Sample File Name");
        return fileRepository.save(file)
                .flatMap(savedFile -> ServerResponse.ok().bodyValue(savedFile))
                .switchIfEmpty(ServerResponse.badRequest().bodyValue("Failed to save file"));
    }

}
