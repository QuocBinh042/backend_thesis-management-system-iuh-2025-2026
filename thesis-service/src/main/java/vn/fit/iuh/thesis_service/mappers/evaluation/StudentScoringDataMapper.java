package vn.fit.iuh.thesis_service.mappers.evaluation;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import vn.fit.iuh.thesis_service.domain.evaluation.StudentScoringData;
import vn.fit.iuh.thesis_service.dtos.request.evaluation.StudentScoringDataRequest;
import vn.fit.iuh.thesis_service.dtos.response.evaluation.StudentScoringDataResponse;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file StudentScoringDataMapper.java
 * @date 8/1/2025 9:55 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Mapper(componentModel = "spring")
public interface StudentScoringDataMapper {

    @Mapping(target = "id", ignore = true)
    StudentScoringData toEntity(StudentScoringDataRequest request);

    StudentScoringDataResponse toResponse(StudentScoringData entity);
}
