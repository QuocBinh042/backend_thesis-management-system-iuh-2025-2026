package vn.fit.iuh.thesis_service.mappers.registration;


import org.mapstruct.Mapper;
import vn.fit.iuh.thesis_service.domain.registration.SupervisorRegistrationPeriod;
import vn.fit.iuh.thesis_service.dtos.request.registration.SupervisorRegistrationPeriodCreateRequest;
import vn.fit.iuh.thesis_service.dtos.response.registration.*;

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

    SupervisorAssignmentPeriodResponse toAssignmentPeriodResponse(SupervisorRegistrationPeriod entity);

    SupervisorRegistrationPeriodUpdateResponse toResponseUpdate(SupervisorRegistrationPeriod entity);
} 