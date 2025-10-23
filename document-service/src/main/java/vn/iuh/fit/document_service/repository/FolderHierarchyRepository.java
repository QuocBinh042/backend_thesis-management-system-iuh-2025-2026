package vn.iuh.fit.document_service.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import vn.iuh.fit.document_service.entity.FolderHierarchy;
import vn.iuh.fit.document_service.entity.FolderHierarchyId;

@Repository
public interface FolderHierarchyRepository extends JpaRepository<FolderHierarchy, FolderHierarchyId> {
    List<FolderHierarchy> findByAncestor_Id(UUID ancestorId);

    List<FolderHierarchy> findByDescendant_Id(UUID descendantId);
}