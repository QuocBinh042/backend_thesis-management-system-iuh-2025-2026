package vn.fit.iuh.thesis_service.repositories.evaluation;

import org.springframework.data.mongodb.repository.MongoRepository;
import vn.fit.iuh.thesis_service.domain.evaluation.StudentScoringData;

import java.util.List;
import java.util.Optional;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file StudentScoringDataRepository.java
 * @date 8/1/2025 7:24 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
public interface StudentScoringDataRepository extends MongoRepository<StudentScoringData, String> {

    Optional<StudentScoringData> findByStudentId(String studentId);

    List<StudentScoringData> findByStudentIdIn(List<String> studentIds);

    List<StudentScoringData> findByCalculationMethod(String calculationMethod);
}