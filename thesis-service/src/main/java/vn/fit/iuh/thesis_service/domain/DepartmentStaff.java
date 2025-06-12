package vn.fit.iuh.thesis_service.domain;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file DepartmentStaff.java
 * @date 6/10/2025 11:48 AM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Document("department_staffs")
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
public class DepartmentStaff extends Auditable {
    @Id
    private String id;

    private String userId;

    private String departmentId;

    private String departmentName;

    private boolean isActive;
}
