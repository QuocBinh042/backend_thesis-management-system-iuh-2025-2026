package vn.iuh.fit.document_service.repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ObjectRepository extends JpaRepository<vn.iuh.fit.document_service.entity.Object, UUID> {
    Optional<vn.iuh.fit.document_service.entity.Object> findByObjectHash(String objectHash);

}
