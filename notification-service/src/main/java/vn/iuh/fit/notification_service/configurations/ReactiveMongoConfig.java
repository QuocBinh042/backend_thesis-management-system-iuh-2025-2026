package vn.iuh.fit.notification_service.configurations;

import org.springframework.context.annotation.Configuration;
import org.springframework.data.mongodb.repository.config.EnableReactiveMongoRepositories;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file ReactiveMongoConfig.java
 * @date 5/30/2025 2:38 AM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */

@Configuration
@EnableReactiveMongoRepositories(basePackages = "vn.iuh.fit.notification.repositories")
public class ReactiveMongoConfig  {


}

