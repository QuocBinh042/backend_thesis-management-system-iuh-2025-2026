package vn.iuh.fit.identity.services;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import vn.iuh.fit.identity.domain.User;
import vn.iuh.fit.identity.domain.request.ReqCreateUserDto;
import vn.iuh.fit.identity.domain.request.ReqSaveStudentsDTO;
import vn.iuh.fit.identity.domain.response.ResCreateUserDto;

import java.util.List;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file UserService.java
 * @date 6/4/2025 2:17 AM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */

public interface UserService {
    Mono<User> getUserByUsernameReactive(String username);
    Mono<ResCreateUserDto> saveStudent(ReqCreateUserDto reqCreateUserDto);
    Mono<Boolean> saveStudents(List<ReqSaveStudentsDTO> reqSaveStudentsDTOList);
}
