package vn.fit.iuh.thesis_service.mappers.evaluation;

import org.mapstruct.*;
import vn.fit.iuh.thesis_service.domain.evaluation.StudentResult;
import vn.fit.iuh.thesis_service.dtos.request.evaluation.StudentResultCreateRequest;
import vn.fit.iuh.thesis_service.dtos.response.evaluation.StudentResultResponse;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file StudentResultMapper.java
 * @date 8/1/2025 9:54 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Mapper(componentModel = "spring")
public interface StudentResultMapper {

    StudentResult toEntity(StudentResultCreateRequest request);

    StudentResultResponse toResponse(StudentResult entity);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", ignore = true)
    void updateEntity(@MappingTarget StudentResult entity, StudentResultCreateRequest request);
}