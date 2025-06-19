package vn.iuh.fit.file.controllers;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;
import vn.iuh.fit.file.services.grpc.HelloGrpcClient;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file FileController.java
 * @date 6/15/2025 5:16 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Slf4j
@RestController
@RequiredArgsConstructor
public class FileController {
    private final static String THESIS_SERVICE_URL = "http://localhost:8083/api/v1/thesis/";
    private final WebClient webClient;
    private final HelloGrpcClient helloGrpcClient;

    @GetMapping("/api/v1/file/test")
    public String test() {
        return helloGrpcClient.sayHello("Le Van A");
    }


    @GetMapping("/api/v1/file/home")
    public Mono<String> home() {
        return Mono.just("Welcome to the File Management Service");
    }

    @GetMapping("/api/v1/file/call-thesis")
    public Mono<String> callThesis() {
        return webClient.get()
                .uri(THESIS_SERVICE_URL + "home")
                .retrieve()
                .bodyToMono(String.class)
                .doOnError(error -> log.error("Error calling thesis service: {}", error.getMessage()));
    }
}
