package vn.fit.iuh.thesis_service.mappers.academic;

import org.mapstruct.*;
import vn.fit.iuh.thesis_service.domain.academic.ClassGroup;
import vn.fit.iuh.thesis_service.dtos.request.academic.ClassGroupRequest;
import vn.fit.iuh.thesis_service.dtos.response.academic.*;

import java.util.List;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file ClassGroupMapper.java
 * @date 6/11/2025 3:11 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Mapper(componentModel = "spring")
public interface ClassGroupMapper {
    @Mapping(target = "id", ignore = true)
    ClassGroup toEntity(ClassGroupRequest request);

    ClassGroupResponse toResponse(ClassGroup entity);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", ignore = true)
    void updateEntity(@MappingTarget ClassGroup entity, ClassGroupRequest request);

    ClassGroupFindByCodeResponse toFindByCodeResponse(ClassGroup entity);

    ClassGroupFindByMajorIdResponse toFindByMajorId(ClassGroup classGroup);

    List<ClassGroupFindByCohortIdAndMajorIdResponse> toFindByCohortIdAndMajorIdResponses(List<ClassGroup> classGroups);

    ClassGroupDetailResponse toDetailResponse(ClassGroup classGroup);

    List<ClassGroupDetailResponse> toDetailResponses(List<ClassGroup> classGroups);
}
