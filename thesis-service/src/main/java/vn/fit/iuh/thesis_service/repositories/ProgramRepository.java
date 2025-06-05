package vn.fit.iuh.thesis_service.repositories;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;
import vn.fit.iuh.thesis_service.domain.Program;


/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file ProgramRepository.java
 * @date 6/4/2025 12:44 AM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */

@Repository
public interface ProgramRepository extends MongoRepository<Program, String> {
}
