package vn.fit.iuh.thesis_service.dtos.response.academic;

import lombok.*;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file MajorSelectOptionsResponse.java
 * @date 8/14/2025 8:13 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class MajorSelectOptionsResponse {
    private String id;
    private String facultyId;
    private String facultyName;
    private String code;
    private String name;
    private boolean isActive;
}
