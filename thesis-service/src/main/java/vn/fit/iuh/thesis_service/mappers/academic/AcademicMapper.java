package vn.fit.iuh.thesis_service.mappers.academic;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import vn.fit.iuh.thesis_service.domain.academic.AcademicHistory;
import vn.fit.iuh.thesis_service.dtos.request.academic.AcademicCreateRequest;
import vn.fit.iuh.thesis_service.dtos.response.academic.AcademicCreateResponse;

@Mapper(componentModel = "spring")
public interface AcademicMapper {
    AcademicCreateResponse toResponse(AcademicHistory entity);

    AcademicHistory toEntity(AcademicCreateRequest request);
}
