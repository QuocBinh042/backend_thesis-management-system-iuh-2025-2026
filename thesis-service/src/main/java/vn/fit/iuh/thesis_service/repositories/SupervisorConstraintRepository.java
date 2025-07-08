package vn.fit.iuh.thesis_service.repositories;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;
import vn.fit.iuh.thesis_service.domain.SupervisorConstraint;

@Repository
public interface SupervisorConstraintRepository extends MongoRepository<SupervisorConstraint, String> {
}
