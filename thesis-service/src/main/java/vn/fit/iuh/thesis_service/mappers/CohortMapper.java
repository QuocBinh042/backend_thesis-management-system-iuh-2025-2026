package vn.fit.iuh.thesis_service.mappers;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import vn.fit.iuh.thesis_service.domain.Cohort;
import vn.fit.iuh.thesis_service.dtos.request.CohortCreateRequest;
import vn.fit.iuh.thesis_service.dtos.request.CohortRequest;
import vn.fit.iuh.thesis_service.dtos.response.CohortFindByNameResponse;
import vn.fit.iuh.thesis_service.dtos.response.CohortResponse;
import vn.fit.iuh.thesis_service.dtos.response.CohortSelectAllOptionResponse;

import java.util.List;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file CohortMapper.java
 * @date 6/8/2025 5:01 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Mapper(componentModel = "spring")
public interface CohortMapper {
    @Mapping(target = "id", ignore = true)
    Cohort toEntity(CohortRequest request);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "programVersionId", ignore = true)
    @Mapping(target = "stageTimings", ignore = true)
    Cohort toEntity(CohortCreateRequest request);

    CohortResponse toResponse(Cohort cohort);

    CohortFindByNameResponse toResponseFindByName(Cohort cohort);

    List<CohortSelectAllOptionResponse> toSelectAllOptionResponse(List<Cohort> cohort);
}
