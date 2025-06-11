package vn.fit.iuh.thesis_service.domain;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.List;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file Department.java
 * @date 6/8/2025 4:18 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Document("departments")
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
public class Department extends Auditable{
    @Id
    private String id;

    private String code;

    private String name;

    private boolean isActive;

    private List<String> majors;

}
