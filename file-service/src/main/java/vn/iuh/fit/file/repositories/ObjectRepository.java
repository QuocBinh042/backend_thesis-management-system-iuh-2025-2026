package vn.iuh.fit.file.repositories;

import java.util.UUID;

import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ObjectRepository extends ReactiveCrudRepository<vn.iuh.fit.file.domain.Object, UUID> {

}
