package vn.fit.iuh.thesis_service.mappers;

import org.mapstruct.*;
import vn.fit.iuh.thesis_service.domain.Supervisor;
import vn.fit.iuh.thesis_service.dtos.request.SupervisorRequest;
import vn.fit.iuh.thesis_service.dtos.response.SupervisorResponse;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file SupervisorMapper.java
 * @date 6/11/2025 3:11 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Mapper(componentModel = "spring", uses = {DateTimeMapper.class})
public interface SupervisorMapper {
    @Mapping(target = "id", ignore = true)
    Supervisor toEntity(SupervisorRequest request);

    @Mapping(target = "createdAt", source = "createdAt", qualifiedByName = "instantToLocalDateTime")
    @Mapping(target = "updatedAt", source = "updatedAt", qualifiedByName = "instantToLocalDateTime")
    SupervisorResponse toResponse(Supervisor entity);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", ignore = true)
    void updateEntity(@MappingTarget Supervisor entity, SupervisorRequest request);
}
