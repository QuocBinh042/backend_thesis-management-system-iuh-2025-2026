package vn.fit.iuh.thesis_service.mappers.committee;

import org.mapstruct.*;
import vn.fit.iuh.thesis_service.domain.committee.CommitteeMember;
import vn.fit.iuh.thesis_service.dtos.request.committee.CommitteeMemberRequest;
import vn.fit.iuh.thesis_service.dtos.response.committee.CommitteeMemberResponse;
/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file CommitteeMemberMapper.java
 * @date 8/12/2025 8:43 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Mapper(componentModel = "spring")
public interface CommitteeMemberMapper {

    @Mapping(target = "invitedAt", expression = "java(java.time.LocalDateTime.now())")
    @Mapping(target = "confirmedAt", ignore = true)
    CommitteeMember toEntity(CommitteeMemberRequest request);

    CommitteeMemberResponse toResponse(CommitteeMember entity);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "invitedAt", ignore = true)
    void updateEntity(@MappingTarget CommitteeMember entity, CommitteeMemberRequest request);
}