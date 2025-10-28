package vn.iuh.fit.document_service.repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import vn.iuh.fit.document_service.entity.Folder;

@Repository
public interface FolderRepository extends JpaRepository<Folder, UUID> {
    Optional<Folder> findByNameAndParentId(String name, UUID parentId);

    @Query("SELECT f FROM Folder f LEFT JOIN FETCH f.children WHERE f.id = :id")
    Optional<Folder> findByIdWithChildren(@Param("id") UUID id);

    @Query("SELECT f FROM Folder f LEFT JOIN FETCH f.ancestors fa LEFT JOIN FETCH fa.ancestor WHERE f.id = :id")
    Optional<Folder> findByIdWithAncestors(@Param("id") UUID id);

}
