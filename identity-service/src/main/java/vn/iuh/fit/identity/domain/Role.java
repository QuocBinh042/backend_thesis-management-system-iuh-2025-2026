package vn.iuh.fit.identity.domain;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.Set;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file Role.java
 * @date 5/7/2025 9:38 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Document(collection = "roles")
public class Role extends Auditable {
    @Id
    private String id;
    private String name;

    private String description;

    private Set<String> permissions;

    public String getName() {
        return name;
    }

}
