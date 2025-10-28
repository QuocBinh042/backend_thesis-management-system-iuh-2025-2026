package vn.fit.iuh.thesis_service.repositories.academic;

import java.time.Instant;
import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import vn.fit.iuh.thesis_service.domain.academic.AcademicHistory;

@Repository
public interface AcademicHistoryRepository extends MongoRepository<AcademicHistory, String> {
    List<AcademicHistory> findByUserIdAndEffectiveDateGreaterThanEqualOrderByEffectiveDateAsc(
            String userId,
            Instant effectiveDate);
    
    List<AcademicHistory> findByUserIdOrderByEffectiveDateDesc(String userId);
}
