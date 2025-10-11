package vn.fit.iuh.thesis_service.mappers.registration;

import org.mapstruct.Mapper;
import vn.fit.iuh.thesis_service.domain.registration.StudentRegistration;
import vn.fit.iuh.thesis_service.dtos.request.registration.StudentRegistrationCreateRequest;
import vn.fit.iuh.thesis_service.dtos.response.registration.StudentRegistrationResponse;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file StudentRegistrationMapper.java
 * @date 8/4/2025 10:53 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Mapper(componentModel = "spring")
public interface StudentRegistrationMapper {
    StudentRegistration toEntity(StudentRegistrationCreateRequest request);

    StudentRegistrationResponse toResponse(StudentRegistration entity);
}