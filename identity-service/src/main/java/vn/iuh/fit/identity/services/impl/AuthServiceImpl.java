package vn.iuh.fit.identity.services.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseCookie;
import org.springframework.security.authentication.ReactiveAuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextImpl;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import vn.iuh.fit.identity.domain.Role;
import vn.iuh.fit.identity.domain.request.ReqSignInDTO;
import vn.iuh.fit.identity.domain.response.ResAccountDTO;
import vn.iuh.fit.identity.domain.response.ResSignInDTO;
import vn.iuh.fit.identity.mappers.UserMapper;
import vn.iuh.fit.identity.repositories.RoleRepository;
import vn.iuh.fit.identity.repositories.UserRepository;
import vn.iuh.fit.identity.services.AuthService;
import vn.iuh.fit.identity.utils.SecurityUtil;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file AuthServiceImpl.java
 * @date 6/4/2025 1:33 AM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */

@Service
@Slf4j
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {
    private final SecurityUtil securityUtil;
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final UserMapper userMapper;
    private final ReactiveAuthenticationManager reactiveAuthenticationManager;

    @Override
    public Mono<ResSignInDTO> signIn(ReqSignInDTO reqSignInDTO) {
        UsernamePasswordAuthenticationToken authenticationToken =
                new UsernamePasswordAuthenticationToken(reqSignInDTO.getUsername(), reqSignInDTO.getPassword());

        return reactiveAuthenticationManager.authenticate(authenticationToken)
                .flatMap(authentication ->
                        userRepository.findByUsername(authentication.getName())
                                .switchIfEmpty(Mono.error(new RuntimeException("User not found")))
                                .flatMap(user ->
                                        roleRepository.findAllByNameIn(user.getRole())
                                                .collectList()
                                                .flatMap(roles -> {
                                                    if (roles.isEmpty()) {
                                                        return Mono.error(new RuntimeException("Role not found"));
                                                    }
                                                    List<String> permissions = roles.stream()
                                                            .flatMap(role -> role.getPermissions().stream())
                                                            .distinct()
                                                            .toList();


                                                    String accessToken = securityUtil.createAccessToken(
                                                            user,
                                                            roles.stream().map(Role::getName).collect(Collectors.toSet()),
                                                            permissions
                                                    );


                                                    Set<String> roleNames = roles.stream()
                                                            .map(Role::getName)
                                                            .collect(Collectors.toSet());
                                                    ResponseCookie cookie = ResponseCookie.from("session_token", accessToken)
                                                            .httpOnly(true).path("/")
                                                            .secure(false)
                                                            .build();

                                                    return Mono.just(userMapper.toResSignInDTO(user, roleNames, accessToken));
                                                })
                                )
                );
    }


    @Override
    public Mono<Boolean> introspect(String token) {
        log.info("Received introspection request with token: {}", token);
        if (token == null || token.isEmpty()) {
            log.warn("Token is null or empty");
            return Mono.just(false);
        }
        if (!token.startsWith("Bearer ")) {
            log.warn("Token does not start with 'Bearer '");
            return Mono.just(false);
        }
        token = token.substring(7);

        return securityUtil.checkToken(token)
                .map(jwt -> {
                    log.info("Token is valid for subject: {}", jwt.getSubject());
                    return true;
                })
                .onErrorResume(e -> {
                    log.warn("JWT validation failed: {}", e.getMessage());
                    return Mono.just(false);
                });
    }

    @Override
    public Mono<ResAccountDTO> getAccount(String username) {
        log.info("Received account request with token: {}", username);

        return userRepository.findByUsername(username)
                .flatMap(user -> {
                    if (user == null) {
                        log.warn("User not found for username: {}", username);
                        return Mono.error(new RuntimeException("User not found"));
                    }

                    return roleRepository.findAllByNameIn(user.getRole())
                            .collectList()
                            .map(roles -> {
                                if (roles.isEmpty()) {
                                    log.warn("No roles found for user: {}", username);
                                    return userMapper.toResAccountDTO(user, Set.of(), Set.of());
                                }

                                Set<String> roleNames = roles.stream()
                                        .map(Role::getName)
                                        .collect(Collectors.toSet());

                                Set<String> permissions = roles.stream()
                                        .flatMap(role -> role.getPermissions().stream())
                                        .collect(Collectors.toSet());

                                return userMapper.toResAccountDTO(user, roleNames, permissions);
                            });
                })
                .switchIfEmpty(Mono.error(new RuntimeException("User not found")));
    }

}
