package vn.iuh.fit.document_service.repository;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import vn.iuh.fit.document_service.entity.Permission;

@Repository
public interface PermissionRepository extends JpaRepository<Permission, UUID> {

}
