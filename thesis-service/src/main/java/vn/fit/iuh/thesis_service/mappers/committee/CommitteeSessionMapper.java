package vn.fit.iuh.thesis_service.mappers.committee;

import org.mapstruct.*;
import vn.fit.iuh.thesis_service.domain.committee.CommitteeSession;
import vn.fit.iuh.thesis_service.dtos.request.committee.CommitteeSessionCreateRequest;
import vn.fit.iuh.thesis_service.dtos.response.committee.CommitteeSessionResponse;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file CommitteeSessionMapper.java
 * @date 8/1/2025 9:53 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Mapper(componentModel = "spring")
public interface CommitteeSessionMapper {

    @Mapping(target = "roleAssignment", ignore = true)
    @Mapping(target = "finalScore", ignore = true)
    @Mapping(target = "finalResult", ignore = true)
    CommitteeSession toEntity(CommitteeSessionCreateRequest request);

    CommitteeSessionResponse toResponse(CommitteeSession entity);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "roleAssignment", ignore = true)
    @Mapping(target = "finalScore", ignore = true)
    @Mapping(target = "finalResult", ignore = true)
    void updateEntity(@MappingTarget CommitteeSession entity, CommitteeSessionCreateRequest request);
}
