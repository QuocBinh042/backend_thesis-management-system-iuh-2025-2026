package vn.iuh.fit.document_service.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import vn.iuh.fit.document_service.entity.Permission;
import vn.iuh.fit.document_service.enums.EntityType;
import vn.iuh.fit.document_service.enums.PrincipalType;

@Repository
public interface PermissionRepository extends JpaRepository<Permission, UUID> {
    List<Permission> findByEntityTypeAndEntityId(EntityType entityType, UUID entityId);

    @Query("""
            SELECT p FROM Permission p
            WHERE p.entityType = :entityType
              AND p.entityId = :entityId
              AND p.principalType = :principalType
              AND ((:principalId IS NULL AND p.principalId IS NULL) OR p.principalId = :principalId)
            """)
    Optional<Permission> findOneForPrincipal(
            @Param("entityType") EntityType entityType,
            @Param("entityId") UUID entityId,
            @Param("principalType") PrincipalType principalType,
            @Param("principalId") String principalId);

    @Query("""
            SELECT CASE WHEN COUNT(p) > 0 THEN true ELSE false END
            FROM Permission p
            WHERE p.entityType = :entityType
              AND p.entityId = :entityId
              AND p.principalType = :principalType
              AND ((:principalId IS NULL AND p.principalId IS NULL) OR p.principalId = :principalId)
            """)
    boolean existsForPrincipal(
            @Param("entityType") EntityType entityType,
            @Param("entityId") UUID entityId,
            @Param("principalType") PrincipalType principalType,
            @Param("principalId") String principalId);
}
