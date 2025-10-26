package vn.iuh.fit.document_service.mappers;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import vn.iuh.fit.document_service.dtos.document_tag.request.DocumentTagRequest;
import vn.iuh.fit.document_service.dtos.document_tag.response.DocumentTagResponse;
import vn.iuh.fit.document_service.entity.DocumentTag;

@Mapper(componentModel = "spring")
public interface DocumentTagMapper {
    @Mapping(source = "document.id", target = "documentId")
    @Mapping(source = "tag.id", target = "tagId")
    DocumentTagResponse toResponse(DocumentTag entity);

    @Mapping(source = "documentId", target = "documentId")
    @Mapping(source = "tagId", target = "tagId")
    DocumentTagResponse toResponseOnlyIds(DocumentTagRequest request);
}