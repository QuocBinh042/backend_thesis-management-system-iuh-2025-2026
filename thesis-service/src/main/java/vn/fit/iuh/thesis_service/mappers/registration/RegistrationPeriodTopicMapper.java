package vn.fit.iuh.thesis_service.mappers.registration;


import org.mapstruct.Mapper;
import vn.fit.iuh.thesis_service.domain.registration.RegistrationPeriodTopic;
import vn.fit.iuh.thesis_service.dtos.request.registration.RegistrationPeriodTopicCreateRequest;
import vn.fit.iuh.thesis_service.dtos.response.registration.RegistrationPeriodTopicCreateResponse;
import vn.fit.iuh.thesis_service.dtos.response.registration.RegistrationPeriodTopicsGetUserByFacultyResponse;
import vn.fit.iuh.thesis_service.dtos.response.registration.RegistrationPeriodTopicsResponse;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file RegistrationPeriodTopic.java
 * @date 7/6/2025 12:43 AM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Mapper(componentModel = "spring")
public interface RegistrationPeriodTopicMapper {
    RegistrationPeriodTopic toEntity(RegistrationPeriodTopicCreateRequest request);

    RegistrationPeriodTopicCreateResponse toCreateResponse(RegistrationPeriodTopic entity);

    RegistrationPeriodTopicsResponse toDto(RegistrationPeriodTopic entity);

    RegistrationPeriodTopicsGetUserByFacultyResponse toGetUserByFacultyResponse(RegistrationPeriodTopic entity);

}
