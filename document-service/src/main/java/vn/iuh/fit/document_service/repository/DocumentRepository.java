package vn.iuh.fit.document_service.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import vn.iuh.fit.document_service.entity.Document;
import vn.iuh.fit.document_service.enums.EntityStatus;

@Repository

public interface DocumentRepository extends JpaRepository<Document, UUID> {
    @Query("""
                SELECT d FROM Document d
                LEFT JOIN FETCH d.currentVersion
                WHERE d.folder.id = :folderId
            """)
    List<Document> findAllByFolderId(@Param("folderId") UUID folderId);

    @Query("""
                SELECT DISTINCT d FROM Document d
                JOIN FETCH d.currentVersion cv
                JOIN FETCH cv.object
                WHERE d.folder.id = :folderId
            """)
    List<Document> findAllWithCurrentVersionAndObjectByFolderId(@Param("folderId") UUID folderId);

    List<Document> findByFolderId(UUID folderId);

    List<Document> findByFolderIsNull();

    boolean existsByFolder_IdAndTitleIgnoreCaseAndIdNot(UUID folderId, String title, UUID id);

    boolean existsByFolderIsNullAndTitleIgnoreCaseAndIdNot(String title, UUID id);

    List<Document> findAllByStatus(EntityStatus status);
}
