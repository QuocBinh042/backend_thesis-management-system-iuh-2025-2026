package vn.fit.iuh.thesis_service.repositories.academic;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;
import vn.fit.iuh.thesis_service.constants.enums.ExtensionStatus;
import vn.fit.iuh.thesis_service.constants.enums.StageKey;
import vn.fit.iuh.thesis_service.domain.academic.ThesisExtension;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file ThesisExtensionRepository.java
 * @date 11/10/2025 11:05 AM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Repository
public interface ThesisExtensionRepository extends MongoRepository<ThesisExtension, String> {
    Page<ThesisExtension> findAllByStatus(ExtensionStatus status, Pageable pageable);

    Page<ThesisExtension> findAllByType(StageKey type, Pageable pageable);

    Page<ThesisExtension> findAllByTypeAndStatus(StageKey type, ExtensionStatus status, Pageable pageable);

    long countByStudentIdAndTypeAndStatus(String studentId, StageKey type, ExtensionStatus status);
}

