package vn.iuh.fit.document_service.repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import vn.iuh.fit.document_service.entity.Tag;

@Repository
public interface TagRepository extends JpaRepository<Tag, UUID>,
        JpaSpecificationExecutor<Tag> {
    Optional<Tag> findByNameIgnoreCase(String name);

    boolean existsByNameIgnoreCase(String name);
}
