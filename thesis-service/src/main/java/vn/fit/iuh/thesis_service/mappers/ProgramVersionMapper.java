package vn.fit.iuh.thesis_service.mappers;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import vn.fit.iuh.thesis_service.domain.ProgramVersion;
import vn.fit.iuh.thesis_service.dtos.request.ProgramVersionRequest;
import vn.fit.iuh.thesis_service.dtos.response.ProgramVersionResponse;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file ProgramVersionMapper.java
 * @date 6/8/2025 5:00 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Mapper(componentModel = "spring", uses = DateTimeMapper.class)
public interface ProgramVersionMapper {
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "updatedBy", ignore = true)
    ProgramVersion toEntity(ProgramVersionRequest request);

    @Mapping(target = "createdAt", source = "createdAt", qualifiedByName = "instantToLocalDateTime")
    @Mapping(target = "updatedAt", source = "updatedAt", qualifiedByName = "instantToLocalDateTime")
    ProgramVersionResponse toResponse(ProgramVersion programVersion);
}
