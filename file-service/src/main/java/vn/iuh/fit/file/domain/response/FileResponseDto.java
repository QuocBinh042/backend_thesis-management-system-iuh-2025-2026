package vn.iuh.fit.file.domain.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file FileResponseDto.java
 * @date 6/13/2025 12:07 AM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class FileResponseDto {
    private String id;
    private String originalFileName;
    private String storedFileName;
    private long size;
    private String contentType;
    private String url;
    private Instant uploadedAt;
    
}

