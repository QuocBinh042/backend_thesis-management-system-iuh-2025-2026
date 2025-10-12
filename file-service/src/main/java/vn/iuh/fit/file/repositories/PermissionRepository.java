package vn.iuh.fit.file.repositories;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import vn.iuh.fit.file.domain.Permission;

@Repository
public interface PermissionRepository extends JpaRepository<Permission, UUID> {

}
