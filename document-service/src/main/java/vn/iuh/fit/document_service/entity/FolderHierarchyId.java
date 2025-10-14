package vn.iuh.fit.document_service.entity;

import java.io.Serializable;
import java.util.UUID;
import lombok.*;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file FolderHierarchyId.java
 * @date 10/12/2025 12:22 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@EqualsAndHashCode
public class FolderHierarchyId implements Serializable {
    private UUID ancestor;
    private UUID descendant;
}
