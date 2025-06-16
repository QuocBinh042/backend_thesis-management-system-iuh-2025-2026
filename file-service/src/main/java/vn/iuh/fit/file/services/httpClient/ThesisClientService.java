package vn.iuh.fit.file.services.httpClient;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file ThesisClientService.java
 * @date 6/15/2025 5:15 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */

@Service
@RequiredArgsConstructor
public class ThesisClientService {

    private final WebClient webClient;

    public Mono<String> callThesisApi() {
        return webClient.get()
                .uri("http://localhost:8083/api/v1/thesis/home")
                .retrieve()
                .bodyToMono(String.class);
    }
}
