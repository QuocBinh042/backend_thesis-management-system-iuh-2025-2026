package vn.fit.iuh.thesis_service.mappers.registration;

import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;
import vn.fit.iuh.thesis_service.domain.registration.CommitteeRegistrationPeriod;
import vn.fit.iuh.thesis_service.dtos.request.registration.CommitteeRegistrationPeriodCreateRequest;
import vn.fit.iuh.thesis_service.dtos.response.registration.CommitteeRegistrationPeriodCreateResponse;
import vn.fit.iuh.thesis_service.dtos.response.registration.CommitteeRegistrationPeriodResponse;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file CommitteeRegistrationPeriodMapper.java
 * @date 9/7/2025 5:27 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Mapper(componentModel = "spring")
public interface CommitteeRegistrationPeriodMapper {
    CommitteeRegistrationPeriod toEntity(CommitteeRegistrationPeriodCreateRequest request);

    CommitteeRegistrationPeriodCreateResponse toCreateResponse(CommitteeRegistrationPeriod entity);

    CommitteeRegistrationPeriodResponse toResponse(CommitteeRegistrationPeriod entity);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void updateEntity(@MappingTarget CommitteeRegistrationPeriod entity, CommitteeRegistrationPeriodCreateRequest request);

}
