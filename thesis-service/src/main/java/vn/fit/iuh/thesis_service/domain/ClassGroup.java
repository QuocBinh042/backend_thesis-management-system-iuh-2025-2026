package vn.fit.iuh.thesis_service.domain;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file ClassGroup.java
 * @date 6/10/2025 1:52 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Document("class_groups")
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
public class ClassGroup extends Auditable{
    @Id
    private String id;

    @Indexed(unique = true)
    private String code;

    private String name;

    private String cohortId;

    private String majorId;

    private boolean isActive;

}
