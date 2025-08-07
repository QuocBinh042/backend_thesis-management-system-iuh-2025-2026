package vn.fit.iuh.thesis_service.mappers.comittee;

import org.mapstruct.Mapper;
import vn.fit.iuh.thesis_service.domain.committee.CommitteeSession;
import vn.fit.iuh.thesis_service.dtos.request.committee.CommitteeSessionRequest;
import vn.fit.iuh.thesis_service.dtos.response.comittee.CommitteeSessionResponse;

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

    CommitteeSession toEntity(CommitteeSessionRequest request);

    CommitteeSessionResponse toResponse(CommitteeSession entity);
}
