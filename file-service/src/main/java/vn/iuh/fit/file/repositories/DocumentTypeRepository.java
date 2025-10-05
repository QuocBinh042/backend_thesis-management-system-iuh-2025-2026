package vn.iuh.fit.file.repositories;

import java.util.UUID;

import org.springframework.data.domain.Pageable;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import org.springframework.stereotype.Repository;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import vn.iuh.fit.file.domain.DocumentType;
import vn.iuh.fit.file.enums.EntityStatus;

@Repository
public interface DocumentTypeRepository extends ReactiveCrudRepository<DocumentType, UUID> {
    Mono<Boolean> existsByCode(String code);

    @Query("SELECT * FROM document_types WHERE id = :id AND status = :status")
    Mono<DocumentType> findByIdAndStatus(UUID id, EntityStatus status);

    Flux<DocumentType> findAll();

}
