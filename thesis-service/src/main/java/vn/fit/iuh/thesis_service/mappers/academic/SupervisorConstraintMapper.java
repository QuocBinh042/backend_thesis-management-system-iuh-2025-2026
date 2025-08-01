package vn.fit.iuh.thesis_service.mappers.academic;

import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;
import org.mapstruct.factory.Mappers;
import vn.fit.iuh.thesis_service.domain.academic.SupervisorConstraint;
import vn.fit.iuh.thesis_service.dtos.request.academic.SupervisorConstraintRequest;
import vn.fit.iuh.thesis_service.dtos.response.academic.SupervisorConstraintResponse;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file SupervisorConstraintMapper.java
 * @date 7/8/2025 8:14 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Mapper(componentModel = "spring")
public interface SupervisorConstraintMapper {
    SupervisorConstraintMapper INSTANCE = Mappers.getMapper(SupervisorConstraintMapper.class);

    SupervisorConstraint toEntity(SupervisorConstraintRequest request);
    SupervisorConstraintResponse toResponse(SupervisorConstraint entity);
    void updateEntityFromRequest(SupervisorConstraintRequest request, @MappingTarget SupervisorConstraint entity);
}
