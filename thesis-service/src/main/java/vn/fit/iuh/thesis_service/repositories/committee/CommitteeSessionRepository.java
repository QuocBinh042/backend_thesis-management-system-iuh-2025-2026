package vn.fit.iuh.thesis_service.repositories.committee;


import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;
import vn.fit.iuh.thesis_service.constants.enums.SessionStatus;
import vn.fit.iuh.thesis_service.domain.committee.CommitteeSession;

import java.util.List;
import java.util.Optional;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file CommitteeSessionRepository.java
 * @date 8/1/2025 7:24 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Repository
public interface CommitteeSessionRepository extends MongoRepository<CommitteeSession, String> {

    List<CommitteeSession> findByStudentId(String studentId);

    List<CommitteeSession> findByStudentIdAndStatus(String studentId, SessionStatus status);

    Page<CommitteeSession> findByStudentId(String studentId, Pageable pageable);

    List<CommitteeSession> findByStatus(SessionStatus status);

    Optional<CommitteeSession> findByCommitteeIdAndStudentId(String committeeId, String studentId);

    List<CommitteeSession> findByCommitteeId(String committeeId);

    boolean existsByCommitteeIdAndStudentId(String committeeId, String studentId);
}