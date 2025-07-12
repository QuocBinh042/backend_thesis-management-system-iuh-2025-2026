package vn.fit.iuh.thesis_service.mappers;


import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import vn.fit.iuh.thesis_service.domain.SupervisorRegistrationPeriod;
import vn.fit.iuh.thesis_service.dtos.request.SupervisorRegistrationPeriodCreateRequest;
import vn.fit.iuh.thesis_service.dtos.response.*;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file SupervisorRegistrationPeriodMapper.java
 * @date 6/27/2025 5:15 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Mapper(componentModel = "spring")
public interface SupervisorRegistrationPeriodMapper {
    SupervisorRegistrationPeriodCreateResponse toResponseCreate(SupervisorRegistrationPeriod instructorRegistrationPeriod);


    SupervisorRegistrationPeriodResponse toResponse(SupervisorRegistrationPeriod entity);

    SupervisorRegistrationPeriod toEntity(SupervisorRegistrationPeriodCreateRequest request);

    SupervisorRegistrationPeriodFindByIdResponse toResponseFindById(SupervisorRegistrationPeriod entity);

    InstructorAssignmentPeriodResponse toAssignmentPeriodResponse(SupervisorRegistrationPeriod entity);

    SupervisorRegistrationPeriodUpdateResponse toResponseUpdate(SupervisorRegistrationPeriod entity);
} 