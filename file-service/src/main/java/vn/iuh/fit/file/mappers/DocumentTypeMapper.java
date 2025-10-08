package vn.iuh.fit.file.mappers;

import org.mapstruct.Mapper;

import vn.iuh.fit.file.domain.DocumentType;
import vn.iuh.fit.file.dtos.DocumentType.request.DocumentTypeCreateRequest;
import vn.iuh.fit.file.dtos.DocumentType.response.DocumentTypeCreateResponse;
import vn.iuh.fit.file.dtos.DocumentType.response.DocumentTypeDetailsResponse;
import vn.iuh.fit.file.dtos.DocumentType.response.DocumentTypeResponse;

@Mapper(componentModel = "spring")
public interface DocumentTypeMapper {

    DocumentType toEntity(DocumentTypeCreateRequest request);

    DocumentTypeCreateResponse toResponse(DocumentType entity);

    DocumentTypeDetailsResponse toDetailsResponse(DocumentType entity);

    DocumentTypeResponse toDocumentTypeResponse(DocumentType entity);

}
