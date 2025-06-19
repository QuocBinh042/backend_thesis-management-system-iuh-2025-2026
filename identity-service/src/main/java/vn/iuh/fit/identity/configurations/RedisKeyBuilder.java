package vn.iuh.fit.identity.configurations;

import org.springframework.stereotype.Component;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file RedisKeyBuilder.java
 * @date 6/7/2025 1:46 AM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */

@Component
public class RedisKeyBuilder {

    public String refreshBlacklistKey(String subject, String jti) {
        return String.format("refresh_blacklist_%s_%s", subject, jti);
    }

    public String logoutBlacklistKey(String subject, String jti) {
        return String.format("logout_blacklist_%s_%s", subject, jti);
    }
}
