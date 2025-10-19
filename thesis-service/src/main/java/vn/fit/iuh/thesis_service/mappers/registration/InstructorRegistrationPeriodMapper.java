package vn.fit.iuh.thesis_service.mappers.registration;


import org.mapstruct.*;
import vn.fit.iuh.thesis_service.domain.registration.InstructorRegistrationPeriod;
import vn.fit.iuh.thesis_service.dtos.request.registration.InstructorRegistrationPeriodCreateRequest;
import vn.fit.iuh.thesis_service.dtos.request.registration.InstructorRegistrationPeriodUpdateRequest;
import vn.fit.iuh.thesis_service.dtos.response.registration.*;
import vn.fit.iuh.thesis_service.dtos.response.registration.InstructorAssignmentPeriodResponse;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file InstructorRegistrationPeriodMapper.java
 * @date 6/27/2025 5:15 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Mapper(componentModel = "spring")
public interface InstructorRegistrationPeriodMapper {
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "studentIds", ignore = true)
    @Mapping(target = "enabled", constant = "true")
    @Mapping(target = "createdAt", ignore = true)
    InstructorRegistrationPeriod toEntity(InstructorRegistrationPeriodCreateRequest request);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "cohortId", ignore = true)
    @Mapping(target = "masterTrack", ignore = true)
    @Mapping(target = "majorId", ignore = true)
    @Mapping(target = "instructorIds", ignore = true)
    @Mapping(target = "studentIds", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    void updateEntity(@MappingTarget InstructorRegistrationPeriod entity, InstructorRegistrationPeriodUpdateRequest request);

    InstructorRegistrationPeriodCreateResponse toResponseCreate(InstructorRegistrationPeriod instructorRegistrationPeriod);

    InstructorRegistrationPeriodResponse toResponse(InstructorRegistrationPeriod entity);

    InstructorAssignmentPeriodResponse toAssignmentPeriodResponse(InstructorRegistrationPeriod entity);

    InstructorRegistrationPeriodUpdateResponse toResponseUpdate(InstructorRegistrationPeriod entity);
} 