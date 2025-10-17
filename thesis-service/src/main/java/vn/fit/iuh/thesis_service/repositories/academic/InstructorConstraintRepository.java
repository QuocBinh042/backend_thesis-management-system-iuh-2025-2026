package vn.fit.iuh.thesis_service.repositories.academic;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;
import vn.fit.iuh.thesis_service.domain.academic.InstructorConstraint;

@Repository
public interface InstructorConstraintRepository extends MongoRepository<InstructorConstraint, String> {
}
