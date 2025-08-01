package vn.fit.iuh.thesis_service.repositories.comittee;


import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import vn.fit.iuh.thesis_service.constants.enums.SessionStatus;
import vn.fit.iuh.thesis_service.domain.committee.CommitteeSession;

import java.time.LocalDate;
import java.util.List;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file CommitteeSessionRepository.java
 * @date 8/1/2025 7:24 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
public interface CommitteeSessionRepository extends MongoRepository<CommitteeSession, String> {

    List<CommitteeSession> findByCommitteeId(String committeeId);

    Page<CommitteeSession> findByStatus(SessionStatus status, Pageable pageable);

    List<CommitteeSession> findByScheduleInfoScheduledDate(LocalDate scheduledDate);

    Page<CommitteeSession> findByCommitteeIdAndStatus(String committeeId, SessionStatus status, Pageable pageable);
}