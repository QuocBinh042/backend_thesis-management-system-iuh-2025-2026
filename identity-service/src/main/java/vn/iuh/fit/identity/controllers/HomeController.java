package vn.iuh.fit.identity.controllers;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file HomeController.java
 * @date 6/6/2025 2:37 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */

@RestController
@RequestMapping("/api/v1/auth")
public class HomeController {
    @GetMapping("/hello")
    public String home() {
        return "Welcome to the Identity Service!";
    }

    @GetMapping("/me")
    public Mono<String> me(Mono<Authentication> authentication) {
        return authentication.map(auth -> "Hello, " + auth.getName() + "! You are authenticated with roles: " + auth.getAuthorities());
    }

    @GetMapping("/profile")
    public Mono<String> getProfile(@AuthenticationPrincipal Jwt principal) {
        return Mono.just("User: " + principal.getSubject());
    }

}
