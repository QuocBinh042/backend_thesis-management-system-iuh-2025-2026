package vn.fit.iuh.thesis_service.controllers;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.reactive.function.client.WebClient;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file HomeController.java
 * @date 5/30/2025 12:09 AM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */

@RestController
@RequiredArgsConstructor
public class HomeController {
    private final WebClient webClient;

    @GetMapping("/home")
    public ResponseEntity<String> home() {
        return ResponseEntity.ok("Welcome to the Thesis Management System API!");
    }


    @GetMapping("/health")
    public ResponseEntity<String> healthCheck() {
        System.out.println("Health check endpoint called");
        try {
            String result = webClient
                    .get()
                    .uri("http://localhost:8082/api/v1/file/home")
                    .retrieve()
                    .bodyToMono(String.class)
                    .block();

            return ResponseEntity.ok("File service says: " + result);
        } catch (Exception e) {
            return ResponseEntity.status(500).body("Error calling file service: " + e.getMessage());
        }
    }

}
