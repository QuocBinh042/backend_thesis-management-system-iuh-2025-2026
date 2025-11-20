package vn.iuh.fit.notification_service.config.env;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file DevProfile.java
 * @date 7/3/2025 6:07 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City
 *            (IUH). All rights reserved.
 * @since 1.0
 */

@Configuration
@Profile("staging")
public class StagingProfile {
    @Bean
    public CommandLineRunner run() {
        return args -> System.out.println("Hello from staging!");
    }
}
