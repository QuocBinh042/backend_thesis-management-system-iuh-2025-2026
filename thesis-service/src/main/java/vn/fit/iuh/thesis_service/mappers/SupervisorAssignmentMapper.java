package vn.fit.iuh.thesis_service.mappers;

import org.mapstruct.*;
import vn.fit.iuh.thesis_service.domain.SupervisorAssignment;
import vn.fit.iuh.thesis_service.dtos.request.SupervisorAssignmentRequest;
import vn.fit.iuh.thesis_service.dtos.response.SupervisorAssignmentResponse;

/**
 * Mapper interface for converting between SupervisorAssignment entity and DTOs.
 *
 * @author IUH Software Development Team
 * @version 1.0
 * @file SupervisorAssignmentMapper.java
 * @date 6/11/2025 3:08 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Mapper(componentModel = "spring", uses = {DateTimeMapper.class})
public interface SupervisorAssignmentMapper {
    @Mapping(target = "id", ignore = true)
    SupervisorAssignment toEntity(SupervisorAssignmentRequest request);

    @Mapping(target = "studentName", ignore = true)
    @Mapping(target = "supervisorName", ignore = true)
    @Mapping(target = "createdAt", source = "createdAt", qualifiedByName = "instantToLocalDateTime")
    @Mapping(target = "updatedAt", source = "updatedAt", qualifiedByName = "instantToLocalDateTime")
    SupervisorAssignmentResponse toResponse(SupervisorAssignment entity);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "status", ignore = true)
    void updateEntity(@MappingTarget SupervisorAssignment entity, SupervisorAssignmentRequest request);
}
