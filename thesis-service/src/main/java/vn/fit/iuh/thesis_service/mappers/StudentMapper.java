package vn.fit.iuh.thesis_service.mappers;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import vn.fit.iuh.thesis_service.domain.Student;
import vn.fit.iuh.thesis_service.dtos.request.StudentRequest;
import vn.fit.iuh.thesis_service.dtos.response.StudentResponse;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file StudentMapper.java
 * @date 6/8/2025 5:01 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Mapper(componentModel = "spring", uses = DateTimeMapper.class)
public interface StudentMapper {
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "updatedBy", ignore = true)
    Student toEntity(StudentRequest request);

    @Mapping(target = "createdAt", source = "createdAt", qualifiedByName = "instantToLocalDateTime")
    @Mapping(target = "updatedAt", source = "updatedAt", qualifiedByName = "instantToLocalDateTime")
    StudentResponse toResponse(Student student);
}
