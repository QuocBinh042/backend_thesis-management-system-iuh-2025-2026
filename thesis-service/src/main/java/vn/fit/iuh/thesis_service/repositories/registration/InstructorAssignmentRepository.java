package vn.fit.iuh.thesis_service.repositories.registration;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;
import vn.fit.iuh.thesis_service.constants.enums.AssignmentStatus;
import vn.fit.iuh.thesis_service.domain.registration.InstructorAssignment;

import java.util.List;

/**
 * Repository interface for managing supervisor assignments.
 *
 * @author IUH Software Development Team
 * @version 1.0
 * @file SupervisorAssignmentRepository.java
 * @date 6/11/2025 3:08 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Repository
public interface InstructorAssignmentRepository extends MongoRepository<InstructorAssignment, String> {
    Page<InstructorAssignment> findAll(Pageable pageable);
    
    List<InstructorAssignment> findByStudentId(String studentId);

    List<InstructorAssignment> findBySupervisorId(String supervisorId);

    List<InstructorAssignment> findByStudentIdAndSupervisorId(String studentId, String supervisorId);

    Page<InstructorAssignment> findByRegistrationPeriod(String registrationPeriodId, Pageable pageable);

    List<InstructorAssignment> findByStatusInAndRegistrationPeriod(List<AssignmentStatus> statuses, String registrationPeriod);

    List<InstructorAssignment> findByStatus(AssignmentStatus status);

}
