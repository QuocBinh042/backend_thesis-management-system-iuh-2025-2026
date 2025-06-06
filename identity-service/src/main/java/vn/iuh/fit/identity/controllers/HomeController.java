package vn.iuh.fit.identity.controllers;

import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.connection.RedisStandaloneConfiguration;
import org.springframework.data.redis.connection.lettuce.LettuceConnectionFactory;
import org.springframework.data.redis.core.ReactiveRedisTemplate;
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
@RequiredArgsConstructor
public class HomeController {
    private final ReactiveRedisTemplate<String, String> reactiveRedisTemplate;


    @GetMapping("/hello")
    public Mono<String> home() {
        return reactiveRedisTemplate.opsForValue()
                .set("hello", "worldsdsadsa")
                .doOnSuccess(ok -> System.out.println("Đã ghi hello=world vào Redis"))
                .then(reactiveRedisTemplate.opsForValue().get("hello"))
                .doOnNext(value -> System.out.println("Giá trị đọc được từ Redis: " + value));
    }

    @GetMapping("/hello-redis")
    public Mono<String> helloRedis() {
        return reactiveRedisTemplate.opsForValue()
                .get("hello")
                .doOnNext(value -> System.out.println("Giá trị đọc được từ Redis: " + value))
                .switchIfEmpty(Mono.just("No value found for key 'hello'"));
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
