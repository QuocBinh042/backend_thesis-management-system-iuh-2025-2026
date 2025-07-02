package vn.fit.iuh.thesis_service.mappers;


import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import vn.fit.iuh.thesis_service.domain.InstructorRegistrationPeriod;
import vn.fit.iuh.thesis_service.dtos.request.InstructorRegistrationPeriodCreateRequest;
import vn.fit.iuh.thesis_service.dtos.response.InstructorAssignmentPeriodResponse;
import vn.fit.iuh.thesis_service.dtos.response.InstructorRegistrationPeriodCreateResponse;
import vn.fit.iuh.thesis_service.dtos.response.InstructorRegistrationPeriodFindByIdResponse;
import vn.fit.iuh.thesis_service.dtos.response.InstructorRegistrationPeriodResponse;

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

    InstructorAssignmentPeriodResponse toAssignmentPeriodResponse(InstructorRegistrationPeriod entity);

}
