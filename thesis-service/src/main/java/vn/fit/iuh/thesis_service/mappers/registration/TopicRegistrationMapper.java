package vn.fit.iuh.thesis_service.mappers.registration;


import org.mapstruct.Mapper;
import vn.fit.iuh.thesis_service.domain.registration.TopicRegistration;
import vn.fit.iuh.thesis_service.dtos.request.registration.TopicRegistrationCreateRequest;
import vn.fit.iuh.thesis_service.dtos.response.registration.TopicRegistrationCreateResponse;
import vn.fit.iuh.thesis_service.dtos.response.registration.TopicRegistrationUpdateResponse;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file TopicRegistration.java
 * @date 7/8/2025 4:54 AM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */

@Mapper(componentModel = "spring")
public interface TopicRegistrationMapper {

    TopicRegistration toEntity(TopicRegistrationCreateRequest response);

    TopicRegistrationCreateResponse toResponse(TopicRegistration entity);

    TopicRegistrationUpdateResponse toUpdateResponse(TopicRegistration entity);
}
