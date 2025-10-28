package vn.iuh.fit.document_service.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import vn.iuh.fit.document_service.entity.DocumentTag;
import vn.iuh.fit.document_service.entity.DocumentTagId;

@Repository
public interface DocumentTagRepository extends JpaRepository<DocumentTag, DocumentTagId> {

    boolean existsByDocumentIdAndTagId(UUID documentId, UUID tagId);

    void deleteByDocumentIdAndTagId(UUID documentId, UUID tagId);

    List<DocumentTag> findByDocumentId(UUID documentId);

    List<DocumentTag> findByTagId(UUID tagId);
}