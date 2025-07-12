package vn.fit.iuh.thesis_service.dtos.request;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file SupervisorRemoveInstructorsToPeriodRequest.java
 * @date 7/1/2025 3:43 AM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */

@Getter
@Setter
public class SupervisorRemoveInstructorsToPeriodRequest {
    private String id;
    private String instructorId;
} 