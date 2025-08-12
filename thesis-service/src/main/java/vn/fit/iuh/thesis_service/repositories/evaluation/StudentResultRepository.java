package vn.fit.iuh.thesis_service.repositories.evaluation;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;
import vn.fit.iuh.thesis_service.constants.enums.SessionResult;
import vn.fit.iuh.thesis_service.domain.evaluation.StudentResult;

import java.util.List;
import java.util.Optional;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file StudentResultRepository.java
 * @date 8/1/2025 7:24 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Repository
public interface StudentResultRepository extends MongoRepository<StudentResult, String> {

    Optional<StudentResult> findByStudentId(String studentId);

    List<StudentResult> findByFinalResult(SessionResult finalResult);

    List<StudentResult> findByFinalScoreGreaterThanEqual(Double minScore);

    List<StudentResult> findByFinalScoreBetween(Double minScore, Double maxScore);

    Page<StudentResult> findByFinalResult(SessionResult finalResult, Pageable pageable);

    boolean existsByStudentId(String studentId);
}