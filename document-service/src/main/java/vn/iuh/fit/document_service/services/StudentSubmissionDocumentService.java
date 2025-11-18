package vn.iuh.fit.document_service.services;

import java.util.List;
import java.util.UUID;

import vn.iuh.fit.document_service.dtos.student_submission_document.request.StudentSubmissionDocumentCreateRequest;
import vn.iuh.fit.document_service.dtos.student_submission_document.response.StudentSubmissionDocumentResponse;

public interface StudentSubmissionDocumentService {
    
    StudentSubmissionDocumentResponse create(StudentSubmissionDocumentCreateRequest request);
    
    StudentSubmissionDocumentResponse findById(UUID id);
    
    List<StudentSubmissionDocumentResponse> findByStudentId(String studentId);
    
    List<StudentSubmissionDocumentResponse> findByIds(List<UUID> ids);
}

