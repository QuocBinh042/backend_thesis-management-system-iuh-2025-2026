package vn.iuh.fit.identity.repositories;


import org.springframework.data.mongodb.repository.ReactiveMongoRepository;
import vn.iuh.fit.identity.domain.Permission;

import java.util.Optional;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file PermissionRepository.java
 * @date 6/3/2025 3:40 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */

public interface PermissionRepository extends ReactiveMongoRepository<Permission, String> {
    Optional<Permission> findByName(String s);
}
