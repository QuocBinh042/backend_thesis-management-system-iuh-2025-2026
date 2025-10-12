package vn.fit.iuh.thesis_service.mappers.committee;

import org.mapstruct.*;
import vn.fit.iuh.thesis_service.domain.committee.Decision;
import vn.fit.iuh.thesis_service.dtos.request.committee.DecisionRequest;
import vn.fit.iuh.thesis_service.dtos.response.committee.DecisionResponse;

import java.util.List;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file DecisionMapper.java
 * @date 8/1/2025 7:30 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Mapper(componentModel = "spring")
public interface DecisionMapper {
    @Mapping(target = "id", ignore = true)
    Decision toEntity(DecisionRequest request);

    DecisionResponse toResponse(Decision entity);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", ignore = true)
    void updateEntity(@MappingTarget Decision entity, DecisionRequest request);

    List<DecisionResponse> toResponseList(List<Decision> entities);
}
