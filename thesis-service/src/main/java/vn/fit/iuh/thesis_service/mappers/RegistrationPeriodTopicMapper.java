package vn.fit.iuh.thesis_service.mappers;


import org.mapstruct.Mapper;
import vn.fit.iuh.thesis_service.domain.RegistrationPeriodTopic;
import vn.fit.iuh.thesis_service.dtos.request.RegistrationPeriodTopicCreateRequest;
import vn.fit.iuh.thesis_service.dtos.response.RegistrationPeriodTopicCreateResponse;
import vn.fit.iuh.thesis_service.dtos.response.RegistrationPeriodTopicsGetUserByFacultyResponse;
import vn.fit.iuh.thesis_service.dtos.response.RegistrationPeriodTopicsResponse;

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
