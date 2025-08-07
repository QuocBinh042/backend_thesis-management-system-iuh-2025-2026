package vn.fit.iuh.thesis_service.configurations;

import org.springframework.context.annotation.Configuration;
import org.springframework.data.mongodb.config.EnableMongoAuditing;
import org.springframework.data.mongodb.repository.config.EnableMongoRepositories;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file MongoConfig.java
 * @date 6/4/2025 12:50 AM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Configuration
//@EnableMongoAuditing(auditorAwareRef = "auditAwareImpl")
@EnableMongoRepositories(basePackages = "vn.fit.iuh.thesis_service.repositories")
public class MongoConfig {
}
