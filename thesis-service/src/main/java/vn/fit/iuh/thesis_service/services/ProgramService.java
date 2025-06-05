package vn.fit.iuh.thesis_service.services;

import vn.fit.iuh.thesis_service.dtos.response.ProgramResponse;

import java.util.List;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file ProgramService.java
 * @date 6/4/2025 12:42 AM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
public interface ProgramService {
    List<ProgramResponse> getAllPrograms();
}
