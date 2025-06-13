package vn.iuh.fit.file.domain.request;

import lombok.AllArgsConstructor;
import lombok.Data;
import org.springframework.http.codec.multipart.FilePart;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file UploadRequestDto.java
 * @date 6/13/2025 12:25 AM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */

@Data
@AllArgsConstructor
public class UploadRequestDto {
    private FilePart file;
    private String folder;
}
