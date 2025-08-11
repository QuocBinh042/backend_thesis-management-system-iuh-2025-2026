package vn.fit.iuh.thesis_service.mappers.academic;

import org.mapstruct.*;
import vn.fit.iuh.thesis_service.domain.academic.ClassGroup;
import vn.fit.iuh.thesis_service.domain.academic.Cohort;
import vn.fit.iuh.thesis_service.domain.academic.Major;
import vn.fit.iuh.thesis_service.dtos.request.academic.ClassGroupRequest;
import vn.fit.iuh.thesis_service.dtos.response.academic.*;

import java.util.List;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file ClassGroupMapper.java
 * @date 6/11/2025 3:11 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Mapper(componentModel = "spring")
public interface ClassGroupMapper {
    @Mapping(target = "id", ignore = true)
    ClassGroup toEntity(ClassGroupRequest request);

    ClassGroupResponse toResponse(ClassGroup entity);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", ignore = true)
    void updateEntity(@MappingTarget ClassGroup entity, ClassGroupRequest request);

    ClassGroupFindByCodeResponse toFindByCodeResponse(ClassGroup entity);

    ClassGroupFindByMajorIdResponse toFindByMajorId(ClassGroup classGroup);

    List<ClassGroupFindByCohortIdAndMajorIdResponse> toFindByCohortIdAndMajorIdResponses(List<ClassGroup> classGroups);

    @BeanMapping(ignoreByDefault = true)
    @Mappings({
            @Mapping(target = "id", source = "classGroup.id"),
            @Mapping(target = "code", source = "classGroup.code"),
            @Mapping(target = "name", source = "classGroup.name"),
            @Mapping(target = "cohortId", source = "classGroup.cohortId"),
            @Mapping(target = "majorId", source = "classGroup.majorId"),
            @Mapping(target = "active", source = "classGroup.active"),

            @Mapping(target = "cohortName", source = "cohort.name"),
            @Mapping(target = "majorName", source = "major.name"),

            @Mapping(target = "createdBy", source = "classGroup.createdBy"),
            @Mapping(target = "createdAt", source = "classGroup.createdAt"),
            @Mapping(target = "updatedBy", source = "classGroup.updatedBy"),
            @Mapping(target = "updatedAt", source = "classGroup.updatedAt")
    })
    ClassGroupDetailResponse toDetailResponseWithFaculty(ClassGroup classGroup, Cohort cohort, Major major);

    default List<ClassGroupDetailResponse> toDetailResponsesWithFaculty(List<ClassGroup> classGroups,
                                                                        List<Cohort> cohorts,
                                                                        List<Major> majors) {
        return classGroups.stream()
                .map(classGroup -> {
                    Cohort cohort = cohorts.stream()
                            .filter(c -> c.getId().equals(classGroup.getCohortId()))
                            .findFirst()
                            .orElse(null);
                    Major major = majors.stream()
                            .filter(m -> m.getId().equals(classGroup.getMajorId()))
                            .findFirst()
                            .orElse(null);
                    return toDetailResponseWithFaculty(classGroup, cohort, major);
                })
                .toList();
    }
}
