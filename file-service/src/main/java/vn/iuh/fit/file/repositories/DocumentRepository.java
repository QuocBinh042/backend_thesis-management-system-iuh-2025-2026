package vn.iuh.fit.file.repositories;

import java.util.UUID;

import org.springframework.data.r2dbc.repository.R2dbcRepository;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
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

public interface DocumentRepository extends ReactiveCrudRepository<Document, UUID> {
}
