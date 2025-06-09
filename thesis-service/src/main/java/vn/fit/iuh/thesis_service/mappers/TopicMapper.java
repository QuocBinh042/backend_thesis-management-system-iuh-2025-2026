package vn.fit.iuh.thesis_service.mappers;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import vn.fit.iuh.thesis_service.domain.Topic;
import vn.fit.iuh.thesis_service.dtos.request.TopicRequest;
import vn.fit.iuh.thesis_service.dtos.response.TopicResponse;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file TopicMapper.java
 * @date 6/8/2025 5:01 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Mapper(componentModel = "spring", uses = DateTimeMapper.class)
public interface TopicMapper {
    @Mapping(target = "topicId", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "updatedBy", ignore = true)
    Topic toEntity(TopicRequest request);

    @Mapping(target = "createdAt", source = "createdAt", qualifiedByName = "instantToLocalDateTime")
    @Mapping(target = "updatedAt", source = "updatedAt", qualifiedByName = "instantToLocalDateTime")
    TopicResponse toResponse(Topic topic);
}
