package vn.iuh.fit.identity.domain;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file Permission.java
 * @date 6/3/2025 3:38 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */

@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Document(collection = "permissions")
public class Permission extends Auditable {
    @Id
    private String id;
    private String name;
    private String module;
    private String description;
}
