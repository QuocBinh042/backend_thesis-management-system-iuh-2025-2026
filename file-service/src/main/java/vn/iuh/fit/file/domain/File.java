package vn.iuh.fit.file.domain;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file File.java
 * @date 5/29/2025 2:38 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */

@Document(collection = "files")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class File {
    @Id
    private String id;
    private String name;
}
