package vn.fit.iuh.thesis_service.mappers.academic;

import org.mapstruct.*;
import vn.fit.iuh.thesis_service.domain.academic.Major;
import vn.fit.iuh.thesis_service.dtos.request.academic.MajorRequest;
import vn.fit.iuh.thesis_service.dtos.response.academic.MajorFindByFacultyIdResponse;
import vn.fit.iuh.thesis_service.dtos.response.academic.MajorResponse;
import vn.fit.iuh.thesis_service.dtos.response.academic.MajorSelectOptionsResponse;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file MajorMapper.java
 * @date 6/11/2025 3:11 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Mapper(componentModel = "spring")
public interface MajorMapper {
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "facultyName", ignore = true)
    Major toEntity(MajorRequest request);

    MajorResponse toResponse(Major entity);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", ignore = true)
    void updateEntity(@MappingTarget Major entity, MajorRequest request);

    @Mapping(target = "isActive", source = "active")
    MajorFindByFacultyIdResponse toFindByFacultyIdResponse(Major entity) ;

    @Mapping(target = "isActive", source = "active")
    MajorSelectOptionsResponse toSelectOptionsResponse(Major response);
}
