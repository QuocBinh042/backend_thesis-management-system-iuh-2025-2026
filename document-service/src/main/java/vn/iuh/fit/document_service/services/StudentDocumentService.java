package vn.iuh.fit.document_service.services;

import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.Pageable;

import vn.iuh.fit.document_service.dtos.PaginationResponse;
import vn.iuh.fit.document_service.dtos.student_document.request.StudentDocumentAssignCohortsRequest;
import vn.iuh.fit.document_service.dtos.student_document.request.StudentDocumentCreateRequest;
import vn.iuh.fit.document_service.dtos.student_document.request.StudentDocumentUpdateRequest;
import vn.iuh.fit.document_service.dtos.student_document.response.StudentDocumentResponse;
import vn.iuh.fit.document_service.enums.EntityStatus;

public interface StudentDocumentService {

    StudentDocumentResponse create(StudentDocumentCreateRequest request);

    StudentDocumentResponse update(UUID id, StudentDocumentUpdateRequest request);

    void delete(UUID id);

    StudentDocumentResponse findById(UUID id);

    PaginationResponse<StudentDocumentResponse> findAll(String keyword, UUID categoryId, EntityStatus status, String degreeLevel, String cohortId, int page, int size);

    StudentDocumentResponse toggleStatus(UUID id, EntityStatus status);

    StudentDocumentResponse copy(UUID id);

    StudentDocumentResponse assignCohorts(UUID id, StudentDocumentAssignCohortsRequest request);

    List<StudentDocumentResponse> findAllByCategoryId(UUID categoryId);

    PaginationResponse<StudentDocumentResponse> findMyDocuments(String keyword, UUID categoryId, String cohortId, int page, int size);
}

