package vn.iuh.fit.file.mappers;

import org.mapstruct.Mapper;

import vn.iuh.fit.file.domain.DocumentType;
import vn.iuh.fit.file.dtos.request.DocumentTypeCreateRequest;
import vn.iuh.fit.file.dtos.response.DocumentTypeCreateResponse;
import vn.iuh.fit.file.dtos.response.DocumentTypeDetailsResponse;
import vn.iuh.fit.file.dtos.response.DocumentTypeResponse;

@Mapper(componentModel = "spring")
public interface DocumentTypeMapper {

    DocumentType toEntity(DocumentTypeCreateRequest request);

    DocumentTypeCreateResponse toResponse(DocumentType entity);

    DocumentTypeDetailsResponse toDetailsResponse(DocumentType entity);

    DocumentTypeResponse toDocumentTypeResponse(DocumentType entity);

}
