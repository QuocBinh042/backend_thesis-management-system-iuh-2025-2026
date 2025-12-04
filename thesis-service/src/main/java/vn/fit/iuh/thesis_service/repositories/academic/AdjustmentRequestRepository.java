package vn.fit.iuh.thesis_service.repositories.academic;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;
import vn.fit.iuh.thesis_service.constants.enums.AdjustmentStatus;
import vn.fit.iuh.thesis_service.constants.enums.AdjustmentType;
import vn.fit.iuh.thesis_service.domain.academic.AdjustmentRequest;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file AdjustmentRequestRepository.java
 * @date 12/3/2025 5:00 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Repository
public interface AdjustmentRequestRepository extends MongoRepository<AdjustmentRequest, String> {

    Page<AdjustmentRequest> findAllByStatus(AdjustmentStatus status, Pageable pageable);

    Page<AdjustmentRequest> findAllByType(AdjustmentType type, Pageable pageable);

    Page<AdjustmentRequest> findAllByTypeAndStatus(AdjustmentType type, AdjustmentStatus status, Pageable pageable);

    long countByStudentIdAndTypeAndStatus(String studentId, AdjustmentType type, AdjustmentStatus status);
}

