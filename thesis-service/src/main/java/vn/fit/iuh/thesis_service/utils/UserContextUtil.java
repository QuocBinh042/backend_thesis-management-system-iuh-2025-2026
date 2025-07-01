package vn.fit.iuh.thesis_service.utils;

import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file UserContextUtil.java
 * @date 7/1/2025 10:54 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
public class UserContextUtil {
    private UserContextUtil() {}

    public static String getCurrentUserFacultyId() {
        var authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication instanceof JwtAuthenticationToken jwtAuth) {
            Object facultyIdClaim = jwtAuth.getToken().getClaim("facultyId");
            if (facultyIdClaim != null) {
                return facultyIdClaim.toString();
            }
        }
        return null;
    }
}

