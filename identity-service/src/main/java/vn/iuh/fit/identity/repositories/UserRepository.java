package vn.iuh.fit.identity.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import vn.iuh.fit.identity.domain.User;

import java.util.UUID;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file UserRepository.java
 * @date 5/7/2025 3:27 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */

@Repository
public interface UserRepository extends JpaRepository<User, UUID> {
}
