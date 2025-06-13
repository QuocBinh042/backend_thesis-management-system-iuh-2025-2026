package vn.iuh.fit.file.domain;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file File.java
 * @date 5/29/2025 2:38 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */

@Document(collection = "file_mgmt")
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class FileMgmt {
    @Id
    private String id;
    private String originalFileName;
    private String storedFileName;
    private long size;
    private String contentType;
    private String url;
    private Instant uploadedAt;
    private String bucket;
    private String folder;
    private String type;
}
