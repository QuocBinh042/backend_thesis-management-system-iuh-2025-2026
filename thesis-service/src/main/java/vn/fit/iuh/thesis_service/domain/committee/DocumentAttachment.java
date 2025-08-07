package vn.fit.iuh.thesis_service.domain.committee;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;
import vn.fit.iuh.thesis_service.constants.enums.DocumentType;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file DocumentAttachment.java
 * @date 8/1/2025 7:24 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Document(collection = "document_attachments")
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
public class DocumentAttachment {

    @Id
    private String id;

    @Field(name = "file_name")
    private String fileName;

    @Field(name = "document_type")
    private DocumentType documentType;

    @Field(name = "file_path")
    private String filePath;

    private String description;

    @Field(name = "file_size")
    private Long fileSize;

    @Field(name = "file_type")
    private String fileType;
}