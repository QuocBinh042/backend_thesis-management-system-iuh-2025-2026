package vn.fit.iuh.thesis_service.mappers;

import org.mapstruct.*;
import vn.fit.iuh.thesis_service.domain.DepartmentStaff;
import vn.fit.iuh.thesis_service.dtos.request.DepartmentStaffRequest;
import vn.fit.iuh.thesis_service.dtos.response.DepartmentStaffResponse;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file DepartmentStaffMapper.java
 * @date 6/11/2025 3:11 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Mapper(componentModel = "spring", uses = {DateTimeMapper.class})
public interface DepartmentStaffMapper {
    @Mapping(target = "id", ignore = true)
    DepartmentStaff toEntity(DepartmentStaffRequest request);

    @Mapping(target = "createdAt", source = "createdAt", qualifiedByName = "instantToLocalDateTime")
    @Mapping(target = "updatedAt", source = "updatedAt", qualifiedByName = "instantToLocalDateTime")
    DepartmentStaffResponse toResponse(DepartmentStaff entity);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", ignore = true)
    void updateEntity(@MappingTarget DepartmentStaff entity, DepartmentStaffRequest request);
}
