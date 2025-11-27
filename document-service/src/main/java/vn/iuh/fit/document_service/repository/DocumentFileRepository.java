package vn.iuh.fit.document_service.repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import vn.iuh.fit.document_service.entity.DocumentFile;

@Repository
public interface DocumentFileRepository extends JpaRepository<DocumentFile, UUID> {

    Optional<DocumentFile> findById(UUID id);

    Optional<DocumentFile> findByStudentDocumentId(UUID studentDocumentId);

    Optional<DocumentFile> findByObjectName(String objectName);

    void deleteByStudentDocumentId(UUID studentDocumentId);
}









