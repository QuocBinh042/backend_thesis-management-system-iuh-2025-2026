package vn.fit.iuh.thesis_service.dtos.response;

import lombok.*;
import org.springframework.data.mongodb.core.index.Indexed;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file FacultySelectOptionsResponse.java
 * @date 6/17/2025 4:34 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class FacultySelectOptionsResponse {
    private String id;
    private String code;
    private String name;
    private Boolean isActive;
}
