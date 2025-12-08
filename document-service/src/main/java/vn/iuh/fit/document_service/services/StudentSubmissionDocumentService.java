package vn.iuh.fit.document_service.services;

import java.util.List;
import java.util.UUID;

import vn.iuh.fit.document_service.dtos.request.StudentSubmissionDocumentCreateRequest;
import vn.iuh.fit.document_service.dtos.response.StudentSubmissionDocumentResponse;

public interface StudentSubmissionDocumentService {
    
    StudentSubmissionDocumentResponse create(StudentSubmissionDocumentCreateRequest request);
    
    StudentSubmissionDocumentResponse findById(UUID id);
    
    List<StudentSubmissionDocumentResponse> findByCreatedBy(String createdBy);
    
    List<StudentSubmissionDocumentResponse> findByIds(List<UUID> ids);
}

