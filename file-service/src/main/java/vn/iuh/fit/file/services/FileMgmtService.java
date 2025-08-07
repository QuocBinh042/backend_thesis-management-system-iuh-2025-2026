package vn.iuh.fit.file.services;


import org.springframework.core.io.InputStreamResource;
import org.springframework.http.codec.multipart.FilePart;
import reactor.core.publisher.Mono;
import vn.iuh.fit.file.domain.response.FileResponseDto;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file FileMgmt.java
 * @date 6/12/2025 11:51 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */

public interface FileMgmtService {

    Mono<FileResponseDto> putObject(FilePart file, String folder, String type);

    Mono<InputStreamResource> download(String name);
}
