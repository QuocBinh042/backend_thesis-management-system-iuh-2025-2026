package vn.fit.iuh.thesis_service.dtos.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file ClassGroupResponse.java
 * @date 6/11/2025 2:57 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ClassGroupResponse {
    private String id;
    private String code;
    private String name;
    private String cohortId;
    private String cohortName;
    private String majorId;
    private String majorName;
    private Boolean isActive;
    
    // Audit fields
    private LocalDateTime createdAt;
    private String createdBy;
    private LocalDateTime updatedAt;
    private String updatedBy;
} 