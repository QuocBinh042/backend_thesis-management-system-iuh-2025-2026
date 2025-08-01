package vn.fit.iuh.thesis_service.mappers.evaluation;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import vn.fit.iuh.thesis_service.domain.evaluation.EvaluationCriteria;
import vn.fit.iuh.thesis_service.dtos.request.evaluation.EvaluationCriteriaRequest;
import vn.fit.iuh.thesis_service.dtos.response.evaluation.EvaluationCriteriaResponse;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file EvaluationCriteriaMapper.java
 * @date 8/1/2025 9:54 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Mapper(componentModel = "spring")
public interface EvaluationCriteriaMapper {

    @Mapping(target = "id", ignore = true)
    EvaluationCriteria toEntity(EvaluationCriteriaRequest request);

    EvaluationCriteriaResponse toResponse(EvaluationCriteria entity);
}