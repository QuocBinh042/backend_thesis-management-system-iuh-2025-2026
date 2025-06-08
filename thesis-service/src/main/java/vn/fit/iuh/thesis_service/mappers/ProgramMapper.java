package vn.fit.iuh.thesis_service.mappers;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import vn.fit.iuh.thesis_service.domain.Program;
import vn.fit.iuh.thesis_service.dtos.request.ProgramRequest;
import vn.fit.iuh.thesis_service.dtos.response.ProgramResponse;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file ProgramMapper.java
 * @date 6/4/2025 12:45 AM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Mapper(componentModel = "spring", uses = DateTimeMapper.class)
public interface ProgramMapper {
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "updatedBy", ignore = true)
    Program toEntity(ProgramRequest request);

    @Mapping(target = "createdAt", source = "createdAt", qualifiedByName = "instantToLocalDateTime")
    @Mapping(target = "updatedAt", source = "updatedAt", qualifiedByName = "instantToLocalDateTime")
    ProgramResponse toResponse(Program program);

    ProgramRequest toRequest(Program entity);
}
