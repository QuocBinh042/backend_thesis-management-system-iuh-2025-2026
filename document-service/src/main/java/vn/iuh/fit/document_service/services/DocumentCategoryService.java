package vn.iuh.fit.document_service.services;

import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import vn.iuh.fit.document_service.dtos.PaginationResponse;
import vn.iuh.fit.document_service.dtos.document_category.request.DocumentCategoryCreateRequest;
import vn.iuh.fit.document_service.dtos.document_category.request.DocumentCategoryUpdateRequest;
import vn.iuh.fit.document_service.dtos.document_category.response.DocumentCategoryResponse;
import vn.iuh.fit.document_service.dtos.document_category.response.DocumentCategorySelectOption;
import vn.iuh.fit.document_service.enums.EntityStatus;

public interface DocumentCategoryService {

    DocumentCategoryResponse create(DocumentCategoryCreateRequest request);

    DocumentCategoryResponse update(UUID id, DocumentCategoryUpdateRequest request);

    void delete(UUID id);

    DocumentCategoryResponse findById(UUID id);

    PaginationResponse<DocumentCategoryResponse> findAll(String keyword, EntityStatus status, int page, int size);

    DocumentCategoryResponse toggleStatus(UUID id, EntityStatus status);

    List<DocumentCategorySelectOption> getAllSelectOptions();
}
