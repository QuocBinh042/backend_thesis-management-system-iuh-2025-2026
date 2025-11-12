package vn.iuh.fit.document_service.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import vn.iuh.fit.document_service.entity.Folder;
import vn.iuh.fit.document_service.enums.EntityStatus;

@Repository
public interface FolderRepository extends JpaRepository<Folder, UUID> {
    Optional<Folder> findByNameAndParentId(String name, UUID parentId);

    @Query("SELECT f FROM Folder f LEFT JOIN FETCH f.children WHERE f.id = :id")
    Optional<Folder> findByIdWithChildren(@Param("id") UUID id);

    @Query("SELECT f FROM Folder f LEFT JOIN FETCH f.ancestors fa LEFT JOIN FETCH fa.ancestor WHERE f.id = :id")
    Optional<Folder> findByIdWithAncestors(@Param("id") UUID id);

    boolean existsByParent_IdAndNameIgnoreCaseAndIdNot(UUID parentId, String name, UUID id);

    boolean existsByParentIsNullAndNameIgnoreCaseAndIdNot(String name, UUID id);

    List<Folder> findAllByStatus(EntityStatus status);

    List<Folder> findAllByParent_Id(UUID parentId);

    List<Folder> findAllByParentIsNull();

    Optional<Folder> findFirstByOwnerIdAndParent_Id(String ownerId, UUID parentId);

    Optional<Folder> findFirstByOwnerIdAndParentIsNull(String ownerId);

    @Query("""
            SELECT f.parent.id, COUNT(f.id)
            FROM Folder f
            WHERE f.parent.id IN :parentIds
              AND (f.status IS NULL OR f.status = :activeStatus)
            GROUP BY f.parent.id
            """)
    List<Object[]> countActiveChildren(
            @Param("parentIds") List<UUID> parentIds,
            @Param("activeStatus") EntityStatus activeStatus);
}
