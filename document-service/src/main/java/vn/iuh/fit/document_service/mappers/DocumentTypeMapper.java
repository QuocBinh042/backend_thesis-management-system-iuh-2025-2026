package vn.iuh.fit.document_service.mappers;

import org.mapstruct.Mapper;

import vn.iuh.fit.document_service.dtos.document_type.request.DocumentTypeCreateRequest;
import vn.iuh.fit.document_service.dtos.document_type.response.DocumentTypeCreateResponse;
import vn.iuh.fit.document_service.dtos.document_type.response.DocumentTypeDropDownResponse;
import vn.iuh.fit.document_service.dtos.document_type.response.DocumentTypeResponse;
import vn.iuh.fit.document_service.entity.DocumentType;

@Mapper(componentModel = "spring")
public interface DocumentTypeMapper {
    DocumentType toEntity(DocumentTypeCreateRequest request);

    DocumentTypeCreateResponse toCreateResponse(DocumentType entity);

    DocumentTypeResponse toResponse(DocumentType entity);

    DocumentTypeDropDownResponse toDropDownResponse(DocumentType entity);

}
