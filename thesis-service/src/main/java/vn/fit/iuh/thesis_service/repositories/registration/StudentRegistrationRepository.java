package vn.fit.iuh.thesis_service.repositories.registration;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;
import vn.fit.iuh.thesis_service.domain.registration.StudentRegistration;

import java.util.List;
import java.util.Optional;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file StudentRegistrationRepository.java
 * @date 8/4/2025 10:53 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Repository
public interface StudentRegistrationRepository extends MongoRepository<StudentRegistration, String> {

    // Check if registration exists for student-topic pair
    boolean existsByStudentIdAndTopicId(String studentId, String topicId);

    boolean existsByStudentIdAndTopicIdAndIdNot(String studentId, String topicId, String excludeId);

    Page<StudentRegistration> findByStudentId(String studentId, Pageable pageable);

    Page<StudentRegistration> findByTopicId(String topicId, Pageable pageable);

    List<StudentRegistration> findByStudentId(String studentId);

    List<StudentRegistration> findByTopicId(String topicId);

    Optional<StudentRegistration> findTopByStudentIdOrderByAssignedDateDesc(String studentId);

    Page<StudentRegistration> findByRegistrationPeriodId(String periodId, Pageable pageable);

    @Query("{ 'registrationPeriodId': ?0 }")
    List<StudentRegistration> findByRegistrationPeriodId(String periodId);

    List<StudentRegistration> findByStudentIdIn(List<String> studentIds);

}