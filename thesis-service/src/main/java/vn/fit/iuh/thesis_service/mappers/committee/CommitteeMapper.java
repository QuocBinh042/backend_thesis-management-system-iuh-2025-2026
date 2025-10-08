package vn.fit.iuh.thesis_service.mappers.committee;

import org.mapstruct.*;
import vn.fit.iuh.thesis_service.domain.committee.Committee;
import vn.fit.iuh.thesis_service.dtos.request.committee.CommitteeCreateRequest;
import vn.fit.iuh.thesis_service.dtos.response.committee.CommitteeDetailResponse;
import vn.fit.iuh.thesis_service.dtos.response.committee.CommitteeFilterResponse;
import vn.fit.iuh.thesis_service.dtos.response.committee.CommitteeResponse;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file CommitteeMapper.java
 * @date 8/1/2025 9:52 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Mapper(componentModel = "spring")
public interface CommitteeMapper {

    Committee toEntity(CommitteeCreateRequest request);

    CommitteeResponse toResponse(Committee entity);

    @Mapping(target = "memberIds", source = "members")
    CommitteeFilterResponse toFilterResponse(Committee entity);

    @Mapping(target = "students", source = "studentIds")
    CommitteeDetailResponse toDetailResponse(Committee entity);
}
