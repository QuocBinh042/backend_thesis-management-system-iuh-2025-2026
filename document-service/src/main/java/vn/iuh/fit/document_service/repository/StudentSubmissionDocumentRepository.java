package vn.iuh.fit.document_service.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import vn.iuh.fit.document_service.entity.StudentSubmissionDocument;

@Repository
public interface StudentSubmissionDocumentRepository extends JpaRepository<StudentSubmissionDocument, UUID> {
    
    List<StudentSubmissionDocument> findByStudentId(String studentId);
    
    List<StudentSubmissionDocument> findByIdIn(List<UUID> ids);
}

