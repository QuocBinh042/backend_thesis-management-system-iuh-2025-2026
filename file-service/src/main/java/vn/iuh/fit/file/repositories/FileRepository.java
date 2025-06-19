package vn.iuh.fit.file.repositories;


import org.springframework.data.mongodb.repository.ReactiveMongoRepository;
import vn.iuh.fit.file.domain.FileMgmt;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file FileRepository.java
 * @date 5/29/2025 2:37 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */

public interface FileRepository extends ReactiveMongoRepository<FileMgmt, String> {
}
