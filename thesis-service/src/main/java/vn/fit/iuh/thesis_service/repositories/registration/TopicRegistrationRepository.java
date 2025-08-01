package vn.fit.iuh.thesis_service.repositories.registration;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;
import vn.fit.iuh.thesis_service.domain.registration.TopicRegistration;

import java.util.List;
import java.util.Optional;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file TopicRegistrationRepository.java
 * @date 7/8/2025 4:43 AM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Repository
public interface TopicRegistrationRepository extends MongoRepository<TopicRegistration, String> {
    boolean existsByStudentIdAndRegistrationPeriodId(String studentId, String registrationPeriodId);

    Optional<TopicRegistration> findByStudentId(String studentId);

    List<TopicRegistration> findAllByStudentIdOrderByRegisteredAtDesc(String studentId);

    boolean existsByRegistrationPeriodId(String registrationPeriodId);

    List<TopicRegistration> findAllByRegistrationPeriodId(String registrationPeriodId);
}
