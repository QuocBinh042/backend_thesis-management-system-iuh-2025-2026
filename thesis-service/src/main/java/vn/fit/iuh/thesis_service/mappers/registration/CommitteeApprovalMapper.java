package vn.fit.iuh.thesis_service.mappers.registration;

import org.mapstruct.Mapper;
import vn.fit.iuh.thesis_service.domain.registration.CommitteeApproval;
import vn.fit.iuh.thesis_service.dtos.request.registration.CommitteeApprovalCreateRequest;
import vn.fit.iuh.thesis_service.dtos.response.registration.CommitteeApprovalResponse;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file CommitteeApprovalMapper.java
 * @date 10/24/2025 12:00 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Mapper(componentModel = "spring")
public interface CommitteeApprovalMapper {
    CommitteeApproval toEntity(CommitteeApprovalCreateRequest request);
    
    CommitteeApprovalResponse toResponse(CommitteeApproval entity);
}

