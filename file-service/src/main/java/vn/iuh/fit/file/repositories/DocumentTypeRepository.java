package vn.iuh.fit.file.repositories;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import vn.iuh.fit.file.domain.DocumentType;
import vn.iuh.fit.file.enums.EntityStatus;

@Repository
public interface DocumentTypeRepository extends JpaRepository<DocumentType, UUID> {
    Boolean existsByCode(String code);

    DocumentType findByIdAndStatus(UUID id, EntityStatus status);

}
