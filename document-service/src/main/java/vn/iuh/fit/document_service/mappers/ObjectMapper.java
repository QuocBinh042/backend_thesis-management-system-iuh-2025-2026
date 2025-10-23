package vn.iuh.fit.document_service.mappers;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import vn.iuh.fit.document_service.dtos.object.response.ObjectUploadResponse;

@Mapper(componentModel = "spring")
public interface ObjectMapper {
    @Mapping(target = "id", source = "id")
    ObjectUploadResponse toResponse(vn.iuh.fit.document_service.entity.Object object);
}
