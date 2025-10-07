package vn.iuh.fit.file.controllers;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;
import vn.iuh.fit.file.domain.Document;
import vn.iuh.fit.file.dtos.Document.request.DocumentCreateRequest;
import vn.iuh.fit.file.dtos.Document.response.DocumentCreateResponse;
import vn.iuh.fit.file.services.DocumentService;
import vn.iuh.fit.file.services.grpc.HelloGrpcClient;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file FileController.java
 * @date 6/15/2025 5:16 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City
 *            (IUH). All rights reserved.
 * @since 1.0
 */
@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/documents")
public class DocumentController {
    private final DocumentService documentService;

    @PostMapping()
    public Mono<DocumentCreateResponse> createDocument(@RequestBody DocumentCreateRequest request) {
        return documentService.createDocument(request);
    }

    @GetMapping()
    public Mono<String> getHello() {
        return Mono.just("Hello from File Service");
    }

}
