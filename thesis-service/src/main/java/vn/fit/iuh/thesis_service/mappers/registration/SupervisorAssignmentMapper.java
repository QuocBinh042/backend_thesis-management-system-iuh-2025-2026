package vn.fit.iuh.thesis_service.mappers.registration;

import org.mapstruct.*;
import vn.fit.iuh.thesis_service.domain.registration.SupervisorAssignment;
import vn.fit.iuh.thesis_service.dtos.request.registration.SupervisorAssignmentCreateRequest;
import vn.fit.iuh.thesis_service.dtos.response.registration.SupervisorAssignmentResponse;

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
@Mapper(componentModel = "spring")
public interface SupervisorAssignmentMapper {
    @Mapping(target = "id", ignore = true)
    SupervisorAssignment toEntity(SupervisorAssignmentCreateRequest request);

    SupervisorAssignmentResponse toResponse(SupervisorAssignment entity);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", ignore = true)
    void updateEntity(@MappingTarget SupervisorAssignment entity, SupervisorAssignmentCreateRequest request);
}
