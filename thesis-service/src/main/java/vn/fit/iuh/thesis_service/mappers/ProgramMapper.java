package vn.fit.iuh.thesis_service.mappers;

import org.mapstruct.Mapper;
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
@Mapper(componentModel = "spring")
public interface ProgramMapper {
    Program toEntity(ProgramRequest dto);

    ProgramResponse toResponse(Program entity);

    ProgramRequest toRequest(Program entity);
}
