package vn.fit.iuh.thesis_service.mappers;

import org.mapstruct.*;
import vn.fit.iuh.thesis_service.domain.InstituteStaff;
import vn.fit.iuh.thesis_service.dtos.request.InstituteStaffRequest;
import vn.fit.iuh.thesis_service.dtos.response.InstituteStaffResponse;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file InstituteStaffMapper.java
 * @date 6/11/2025 3:11 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Mapper(componentModel = "spring", uses = {DateTimeMapper.class})
public interface InstituteStaffMapper {
    @Mapping(target = "id", ignore = true)
    InstituteStaff toEntity(InstituteStaffRequest request);

    @Mapping(target = "createdAt", source = "createdAt", qualifiedByName = "instantToLocalDateTime")
    @Mapping(target = "updatedAt", source = "updatedAt", qualifiedByName = "instantToLocalDateTime")
    InstituteStaffResponse toResponse(InstituteStaff entity);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", ignore = true)
    void updateEntity(@MappingTarget InstituteStaff entity, InstituteStaffRequest request);
}
