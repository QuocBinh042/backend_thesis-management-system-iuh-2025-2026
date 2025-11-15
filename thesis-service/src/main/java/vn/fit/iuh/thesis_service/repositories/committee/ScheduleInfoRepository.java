package vn.fit.iuh.thesis_service.repositories.committee;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;
import vn.fit.iuh.thesis_service.constants.enums.ScheduleStatus;
import vn.fit.iuh.thesis_service.domain.committee.ScheduleInfo;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface ScheduleInfoRepository extends MongoRepository<ScheduleInfo, String> {

    List<ScheduleInfo> findByStatus(ScheduleStatus status);

    List<ScheduleInfo> findByCommitteeId(String committeeId);

    List<ScheduleInfo> findByScheduledDateBetween(LocalDate fromDate, LocalDate toDate);
}
