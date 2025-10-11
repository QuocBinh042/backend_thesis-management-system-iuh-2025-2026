package vn.iuh.fit.file.repositories;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import vn.iuh.fit.file.domain.Document;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file FileRepository.java
 * @date 5/29/2025 2:37 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City
 *            (IUH). All rights reserved.
 * @since 1.0
 */

@Repository
public interface DocumentRepository extends JpaRepository<Document, UUID> {
}
