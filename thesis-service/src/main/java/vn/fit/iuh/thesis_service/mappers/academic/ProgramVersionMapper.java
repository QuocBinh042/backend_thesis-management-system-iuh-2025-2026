package vn.fit.iuh.thesis_service.mappers.academic;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import vn.fit.iuh.thesis_service.domain.academic.ProgramVersion;
import vn.fit.iuh.thesis_service.dtos.request.academic.ProgramVersionRequest;
import vn.fit.iuh.thesis_service.dtos.response.academic.ProgramVersionResponse;
import vn.fit.iuh.thesis_service.dtos.response.academic.ProgramVersionListResponse;
import vn.fit.iuh.thesis_service.dtos.response.academic.ProgramVersionBasicResponse;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file ProgramVersionMapper.java
 * @date 6/8/2025 5:00 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Mapper(componentModel = "spring")
public interface ProgramVersionMapper {
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    ProgramVersion toEntity(ProgramVersionRequest request);

    ProgramVersionResponse toResponse(ProgramVersion programVersion);

    ProgramVersionListResponse toListResponse(ProgramVersion programVersion);

    ProgramVersionBasicResponse toBasicResponse(ProgramVersion programVersion);
}
