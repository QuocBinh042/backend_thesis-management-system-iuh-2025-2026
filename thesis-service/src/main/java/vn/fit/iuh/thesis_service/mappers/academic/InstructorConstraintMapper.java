package vn.fit.iuh.thesis_service.mappers.academic;

import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;
import org.mapstruct.factory.Mappers;
import vn.fit.iuh.thesis_service.domain.academic.InstructorConstraint;
import vn.fit.iuh.thesis_service.dtos.request.academic.InstructorConstraintRequest;
import vn.fit.iuh.thesis_service.dtos.response.academic.InstructorConstraintResponse;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file InstructorConstraintMapper.java
 * @date 7/8/2025 8:14 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Mapper(componentModel = "spring")
public interface InstructorConstraintMapper {
    InstructorConstraintMapper INSTANCE = Mappers.getMapper(InstructorConstraintMapper.class);

    InstructorConstraint toEntity(InstructorConstraintRequest request);
    InstructorConstraintResponse toResponse(InstructorConstraint entity);
    void updateEntityFromRequest(InstructorConstraintRequest request, @MappingTarget InstructorConstraint entity);
}
