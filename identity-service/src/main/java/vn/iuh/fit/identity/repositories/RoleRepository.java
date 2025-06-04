package vn.iuh.fit.identity.repositories;


import org.springframework.data.mongodb.repository.ReactiveMongoRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Mono;
import vn.iuh.fit.identity.domain.Role;

import java.util.Optional;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file RoleRepository.java
 * @date 6/3/2025 3:39 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */

@Repository
public interface RoleRepository extends ReactiveMongoRepository<Role, String> {
    Mono<Role> findByName(String name);
}
