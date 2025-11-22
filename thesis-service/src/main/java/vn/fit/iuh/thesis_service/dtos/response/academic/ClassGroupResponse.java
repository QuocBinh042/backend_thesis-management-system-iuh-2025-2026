package vn.fit.iuh.thesis_service.dtos.response.academic;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import vn.fit.iuh.thesis_service.constants.enums.MasterTrack;

import java.time.Instant;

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
    private String majorId;
    private Boolean active;
    private MasterTrack masterTrack;
    private Instant createdAt;
} 