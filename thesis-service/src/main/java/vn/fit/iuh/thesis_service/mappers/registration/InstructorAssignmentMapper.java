package vn.fit.iuh.thesis_service.mappers.registration;

import org.mapstruct.*;
import vn.fit.iuh.thesis_service.domain.registration.InstructorAssignment;
import vn.fit.iuh.thesis_service.dtos.request.registration.InstructorAssignmentCreateRequest;
import vn.fit.iuh.thesis_service.dtos.request.registration.InstructorAssignmentUpdateRequest;
import vn.fit.iuh.thesis_service.dtos.response.registration.InstructorAssignmentResponse;

/**
 * Mapper interface for converting between InstructorAssignment entity and DTOs.
 *
 * @author IUH Software Development Team
 * @version 1.0
 * @file InstructorAssignmentMapper.java
 * @date 6/11/2025 3:08 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Mapper(componentModel = "spring")
public interface InstructorAssignmentMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "histories", ignore = true)
    InstructorAssignment toEntity(InstructorAssignmentCreateRequest request);

    InstructorAssignmentResponse toResponse(InstructorAssignment entity);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "histories", ignore = true)
    void updateEntityFromCreateRequest(@MappingTarget InstructorAssignment entity, InstructorAssignmentCreateRequest request);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "histories", ignore = true)
    @Mapping(target = "studentId", ignore = true)
    @Mapping(target = "instructorId", ignore = true)
    void updateEntityFromUpdateRequest(@MappingTarget InstructorAssignment entity, InstructorAssignmentUpdateRequest request);
}
