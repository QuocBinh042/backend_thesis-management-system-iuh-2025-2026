package vn.fit.iuh.thesis_service.repositories.registration;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;
import vn.fit.iuh.thesis_service.domain.registration.CommitteeApproval;

import java.util.List;
import java.util.Optional;

import vn.fit.iuh.thesis_service.constants.enums.AssignmentStatus;
import vn.fit.iuh.thesis_service.constants.enums.CommitteeType;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file CommitteeApprovalRepository.java
 * @date 10/24/2025 12:00 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Repository
public interface CommitteeApprovalRepository extends MongoRepository<CommitteeApproval, String> {
    
    Page<CommitteeApproval> findByStudentId(String studentId, Pageable pageable);
    
    List<CommitteeApproval> findByStudentId(String studentId);
    
    Page<CommitteeApproval> findByPeriodId(String periodId, Pageable pageable);
    
    List<CommitteeApproval> findByPeriodId(String periodId);

    List<CommitteeApproval> findByPeriodIdAndStatus(String periodId, AssignmentStatus status);
    
    List<CommitteeApproval> findByPeriodIdAndStatusAndApprovalType(String periodId, AssignmentStatus status, CommitteeType approvalType);
    
    Optional<CommitteeApproval> findByStudentIdAndPeriodId(String studentId, String periodId);
    
    boolean existsByStudentIdAndPeriodId(String studentId, String periodId);
}

