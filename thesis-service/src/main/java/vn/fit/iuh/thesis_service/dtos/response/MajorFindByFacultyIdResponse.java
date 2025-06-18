package vn.fit.iuh.thesis_service.dtos.response;

import lombok.*;
import org.springframework.data.mongodb.core.mapping.Field;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file MajorFindByFacultyIdResponse.java
 * @date 6/18/2025 1:14 AM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class MajorFindByFacultyIdResponse {
    private String id;
    private String facultyId;
    private String code;
    private String name;
    private boolean isActive;
}
