package vn.iuh.fit.document_service.repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import vn.iuh.fit.document_service.entity.DocumentType;

@Repository
public interface DocumentTypeRepository
        extends JpaRepository<DocumentType, UUID>, JpaSpecificationExecutor<DocumentType> {

    Optional<DocumentType> findById(UUID id);
}
