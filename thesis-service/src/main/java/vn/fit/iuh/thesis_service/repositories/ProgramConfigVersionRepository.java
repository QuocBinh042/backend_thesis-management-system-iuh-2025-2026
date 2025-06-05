package vn.fit.iuh.thesis_service.repositories;

import org.springframework.data.mongodb.repository.MongoRepository;
import vn.fit.iuh.thesis_service.domain.ProgramConfigVersion;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file ProgramConfigVersionRepository.java
 * @date 6/4/2025 10:49 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
public interface ProgramConfigVersionRepository extends MongoRepository<ProgramConfigVersion, String> {
}
