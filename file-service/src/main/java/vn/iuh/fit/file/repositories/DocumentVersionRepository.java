package vn.iuh.fit.file.repositories;

import java.util.UUID;

import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import org.springframework.stereotype.Repository;

import vn.iuh.fit.file.domain.DocumentVersion;

@Repository
public interface DocumentVersionRepository extends ReactiveCrudRepository<DocumentVersion, UUID> {

}
