package vn.iuh.fit.document_service.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import vn.iuh.fit.document_service.entity.DocumentCategory;
import vn.iuh.fit.document_service.enums.EntityStatus;

@Repository
public interface DocumentCategoryRepository
        extends JpaRepository<DocumentCategory, UUID>, JpaSpecificationExecutor<DocumentCategory> {

    Optional<DocumentCategory> findById(UUID id);

    Page<DocumentCategory> findByStatus(EntityStatus status, Pageable pageable);

    @Query("SELECT DISTINCT c FROM DocumentCategory c " +
            "LEFT JOIN c.roles r " +
            "WHERE (:keyword IS NULL OR :keyword = '' OR " +
            "LOWER(c.name) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
            "LOWER(c.description) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
            "LOWER(r.role) LIKE LOWER(CONCAT('%', :keyword, '%'))) " +
            "AND (:status IS NULL OR c.status = :status) " +
            "AND (:studentRole IS NULL OR EXISTS (SELECT 1 FROM DocumentCategoryRole r2 WHERE r2.category = c AND r2.role = :studentRole))")
    Page<DocumentCategory> searchCategories(
            @Param("keyword") String keyword,
            @Param("status") EntityStatus status,
            @Param("studentRole") String studentRole,
            Pageable pageable);
}

