package vn.fit.iuh.thesis_service.mappers;

import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;
import vn.fit.iuh.thesis_service.domain.Faculty;
import vn.fit.iuh.thesis_service.dtos.request.FacultyRequest;
import vn.fit.iuh.thesis_service.dtos.response.FacultyFindByNameResponse;
import vn.fit.iuh.thesis_service.dtos.response.FacultyResponse;
import vn.fit.iuh.thesis_service.dtos.response.FacultySelectOptionsResponse;

import java.util.List;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file FacultyMapper.java
 * @date 6/12/2025 3:11 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Mapper(componentModel = "spring", uses = {DateTimeMapper.class})
public interface FacultyMapper {
    @Mapping(target = "id", ignore = true)
    Faculty toEntity(FacultyRequest request);

    @Mapping(target = "createdAt", source = "createdAt", qualifiedByName = "instantToLocalDateTime")
    @Mapping(target = "updatedAt", source = "updatedAt", qualifiedByName = "instantToLocalDateTime")
    FacultyResponse toResponse(Faculty entity);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", ignore = true)
    void updateEntity(@MappingTarget Faculty entity, FacultyRequest request);

    FacultyFindByNameResponse toResponseFindByName(Faculty faculty);

    List<FacultySelectOptionsResponse> toSelectOptionsResponse(List<Faculty> faculty);
} 