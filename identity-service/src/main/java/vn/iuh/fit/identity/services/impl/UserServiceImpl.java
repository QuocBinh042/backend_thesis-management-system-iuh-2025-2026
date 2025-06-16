package vn.iuh.fit.identity.services.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import vn.iuh.fit.identity.constants.Roles;
import vn.iuh.fit.identity.domain.User;
import vn.iuh.fit.identity.domain.request.ReqCreateUserDto;
import vn.iuh.fit.identity.domain.response.ResCreateUserDto;
import vn.iuh.fit.identity.exceptions.UserNotFoundException;
import vn.iuh.fit.identity.mappers.UserMapper;
import vn.iuh.fit.identity.repositories.UserRepository;
import vn.iuh.fit.identity.services.UserService;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Set;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file UserServiceImpl.java
 * @date 6/4/2025 2:17 AM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */

@Slf4j
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {
    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    @Override
    public Mono<User> getUserByUsernameReactive(String username) {
        return userRepository.findByUsername(username)
                .switchIfEmpty(Mono.error(new UserNotFoundException("User not found with username: " + username)));
    }
    @Override
    public Mono<ResCreateUserDto> saveStudent(ReqCreateUserDto reqCreateUserDto) {
        User user = userMapper.toUser(reqCreateUserDto);
        String username = user.getUsername();

        return userRepository.findByUsername(username)
                .flatMap(existingUser ->
                        Mono.<ResCreateUserDto>error(new UserNotFoundException("User already exists with username: " + username))
                )
                .switchIfEmpty(Mono.defer(() -> {
                    LocalDate dob = reqCreateUserDto.getDateOfBirth();
                    log.info("dob: " + dob);
                    String rawPassword = dob.format(DateTimeFormatter.ofPattern("ddMMyyyy"));
                    log.info("rawPassword: " + rawPassword);

                    user.setPassword(passwordEncoder.encode(rawPassword));
                    user.setRoles(Set.of(Roles.STUDENT.toString()));

                    return userRepository.save(user)
                            .map(userMapper::toResCreateUserDto);
                }));
    }
}
