package vn.iuh.fit.identity.services.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.ReactiveAuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import vn.iuh.fit.identity.domain.request.ReqSignInDTO;
import vn.iuh.fit.identity.domain.response.ResSignInDTO;
import vn.iuh.fit.identity.mappers.UserMapper;
import vn.iuh.fit.identity.repositories.RoleRepository;
import vn.iuh.fit.identity.repositories.UserRepository;
import vn.iuh.fit.identity.services.AuthService;
import vn.iuh.fit.identity.utils.SecurityUtil;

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
                                        roleRepository.findById(user.getRole())
                                                .switchIfEmpty(Mono.error(new RuntimeException("Role not found")))
                                                .flatMap(role -> {
                                                    log.info("role getPermissions: {}", role.getPermissions());
                                                    String accessToken = securityUtil.createAccessToken(user, role.getName(), role.getPermissions());
                                                    return Mono.just(userMapper.toResSignInDTO(user, role, accessToken));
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
}
