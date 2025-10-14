package vn.fit.iuh.thesis_service.services.academic;

import vn.fit.iuh.thesis_service.domain.academic.InstructorConstraint;
import java.util.List;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file InstructorConstraintService.java
 * @date 7/8/2025 8:14 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
public interface InstructorConstraintService {
    InstructorConstraint create(InstructorConstraint constraint);
    InstructorConstraint update(String id, InstructorConstraint constraint);
    void delete(String id);
    InstructorConstraint findById(String id);
    List<InstructorConstraint> findAll();
}
