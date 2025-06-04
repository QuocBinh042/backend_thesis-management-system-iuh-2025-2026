package vn.iuh.fit.identity.services.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import vn.iuh.fit.identity.domain.User;
import vn.iuh.fit.identity.exceptions.UserNotFoundException;
import vn.iuh.fit.identity.repositories.UserRepository;
import vn.iuh.fit.identity.services.UserService;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file UserServiceImpl.java
 * @date 6/4/2025 2:17 AM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {
    private final UserRepository userRepository;

    @Override
    public Mono<User> getUserByUsernameReactive(String username) {
        return userRepository.findByUsername(username)
                .switchIfEmpty(Mono.error(new UserNotFoundException("User not found with username: " + username)));
    }
}
