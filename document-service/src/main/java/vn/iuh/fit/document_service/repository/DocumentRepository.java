package vn.iuh.fit.document_service.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import vn.iuh.fit.document_service.entity.Document;

@Repository

public interface DocumentRepository extends JpaRepository<Document, UUID> {
    @Query("""
                SELECT d FROM Document d
                LEFT JOIN FETCH d.currentVersion
                WHERE d.folder.id = :folderId
            """)
    List<Document> findAllByFolderId(@Param("folderId") UUID folderId);

    List<Document> findByFolderId(UUID folderId);

}
