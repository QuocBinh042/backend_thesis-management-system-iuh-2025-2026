package vn.fit.iuh.thesis_service.mappers.academic;

import org.mapstruct.*;
import vn.fit.iuh.thesis_service.domain.academic.Topic;
import vn.fit.iuh.thesis_service.dtos.request.academic.TopicRequest;
import vn.fit.iuh.thesis_service.dtos.response.academic.TopicResponse;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file TopicMapper.java
 * @date 6/8/2025 5:01 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Mapper(componentModel = "spring")
public interface TopicMapper {
    @Mapping(target = "id", ignore = true)
    Topic toEntity(TopicRequest request);

    TopicResponse toResponse(Topic entity);

}
