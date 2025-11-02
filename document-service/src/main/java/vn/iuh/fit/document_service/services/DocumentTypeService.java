package vn.iuh.fit.document_service.services;

import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;

import vn.iuh.fit.document_service.dtos.document_type.request.DocumentTypeCreateRequest;
import vn.iuh.fit.document_service.dtos.document_type.response.DocumentTypeCreateResponse;
import vn.iuh.fit.document_service.dtos.document_type.response.DocumentTypeDropDownResponse;
import vn.iuh.fit.document_service.dtos.document_type.response.DocumentTypeResponse;
import vn.iuh.fit.document_service.entity.DocumentType;
import vn.iuh.fit.document_service.enums.DegreeLevel;

public interface DocumentTypeService {
    DocumentTypeCreateResponse createDocumentType(DocumentTypeCreateRequest request);

    Page<DocumentTypeResponse> getAllDocumentTypesPaged(Specification<DocumentType> spec, Pageable pageable,
            DegreeLevel degreeLevel);

    default Page<DocumentTypeResponse> getAllDocumentTypesPaged(Specification<DocumentType> spec, Pageable pageable) {
        return getAllDocumentTypesPaged(spec, pageable, null);
    }

    List<DocumentTypeResponse> getAllDocumentTypes(Specification<DocumentType> spec, DegreeLevel degreeLevel);

    default List<DocumentTypeResponse> getAllDocumentTypes(Specification<DocumentType> spec) {
        return getAllDocumentTypes(spec, null);
    }

    List<DocumentTypeResponse> getAllDocumentTypes();

    DocumentTypeResponse getDocumentTypeById(UUID id);

    void deleteDocumentTypeById(UUID id);

    List<DocumentTypeDropDownResponse> getDocumentTypesForDropdown(DegreeLevel degreeLevel);

    default List<DocumentTypeDropDownResponse> getDocumentTypesForDropdown() {
        return getDocumentTypesForDropdown(null);
    }
}
