package vn.iuh.fit.file.mapper;


import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Mappings;
import vn.iuh.fit.file.domain.FileMgmt;
import vn.iuh.fit.file.domain.response.FileResponseDto;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file FileMgmtMapper.java
 * @date 6/13/2025 12:44 AM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */

@Mapper(componentModel = "spring")
public interface FileMgmtMapper {
    @Mappings({
            @Mapping(source = "id", target = "id"),
            @Mapping(source = "originalFileName", target = "originalFileName"),
            @Mapping(source = "storedFileName", target = "storedFileName"),
            @Mapping(source = "size", target = "size"),
            @Mapping(source = "contentType", target = "contentType"),
            @Mapping(source = "url", target = "url"),
            @Mapping(source = "uploadedAt", target = "uploadedAt")
    })
    FileResponseDto toResponseDto(FileMgmt fileMgmt);
}
