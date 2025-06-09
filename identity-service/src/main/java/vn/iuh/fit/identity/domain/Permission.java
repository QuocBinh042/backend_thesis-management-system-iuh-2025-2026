package vn.iuh.fit.identity.domain;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.NoArgsConstructor;
import lombok.Setter;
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

    public String getName() {
        return name;
    }

    public String getModule() {
        return module;
    }

}
