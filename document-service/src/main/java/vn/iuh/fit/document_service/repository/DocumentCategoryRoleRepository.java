package vn.iuh.fit.document_service.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import vn.iuh.fit.document_service.entity.DocumentCategoryRole;

@Repository
public interface DocumentCategoryRoleRepository extends JpaRepository<DocumentCategoryRole, UUID> {

    List<DocumentCategoryRole> findByCategoryId(UUID categoryId);

    void deleteByCategoryId(UUID categoryId);
}
















