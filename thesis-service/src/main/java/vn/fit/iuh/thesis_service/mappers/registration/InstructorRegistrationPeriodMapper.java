package vn.fit.iuh.thesis_service.mappers.registration;


import org.mapstruct.Mapper;
import vn.fit.iuh.thesis_service.domain.registration.InstructorRegistrationPeriod;
import vn.fit.iuh.thesis_service.dtos.request.registration.InstructorRegistrationPeriodCreateRequest;
import vn.fit.iuh.thesis_service.dtos.response.registration.*;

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
    InstructorRegistrationPeriodCreateResponse toResponseCreate(InstructorRegistrationPeriod instructorRegistrationPeriod);

    InstructorRegistrationPeriodResponse toResponse(InstructorRegistrationPeriod entity);

    InstructorRegistrationPeriod toEntity(InstructorRegistrationPeriodCreateRequest request);

    InstructorRegistrationPeriodFindByIdResponse toResponseFindById(InstructorRegistrationPeriod entity);

    SupervisorAssignmentPeriodResponse toAssignmentPeriodResponse(InstructorRegistrationPeriod entity);

    InstructorRegistrationPeriodUpdateResponse toResponseUpdate(InstructorRegistrationPeriod entity);
} 