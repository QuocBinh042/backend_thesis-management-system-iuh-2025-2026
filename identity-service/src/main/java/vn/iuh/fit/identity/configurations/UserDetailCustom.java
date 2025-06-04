package vn.iuh.fit.identity.configurations;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.ReactiveUserDetailsService;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;
import vn.iuh.fit.identity.repositories.RoleRepository;
import vn.iuh.fit.identity.services.UserService;

import java.util.Collections;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file UserDetailCustom.java
 * @date 6/4/2025 2:08 AM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */

@Component
@RequiredArgsConstructor
public class UserDetailCustom implements ReactiveUserDetailsService {
    private final UserService userService;
    private final RoleRepository roleRepository;

    @Override
    public Mono<UserDetails> findByUsername(String username) {
        return userService.getUserByUsernameReactive(username)
                .switchIfEmpty(Mono.error(new UsernameNotFoundException("User not found")))
                .flatMap(user ->
                        roleRepository.findById(user.getRole())
                                .switchIfEmpty(Mono.error(new RuntimeException("Role not found")))
                                .map(role -> {
                                    return User.withUsername(user.getUsername())
                                            .password(user.getPassword())
                                            .authorities(Collections.singletonList(
                                                    new SimpleGrantedAuthority(role.getName())
                                            ))
                                            .build();
                                })
                );
    }

}
