package vn.fit.iuh.thesis_service.configurations.initializers;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import vn.fit.iuh.thesis_service.constants.enums.AcademicDegree;
import vn.fit.iuh.thesis_service.domain.academic.InstructorConstraint;

import java.util.EnumMap;
import java.util.Map;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file InstructorConstraintInitializer.java
 * @date 6/8/2025 2:58 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Slf4j
@Component
public class InstructorConstraintInitializer {

    /**
     * Thạc sĩ:
     * - Tối đa 2 người hướng dẫn
     * - Bắt buộc có 1 người hướng dẫn trong trường
     * - giới hạn số học viên trên mỗi học hàm:
     * * ASSOCIATE_PROFESSOR: 5
     * * PROFESSOR:           7
     * * DOCTOR:              5
     */
    public InstructorConstraint initMasterInstructorConstraint() {
        InstructorConstraint constraint = new InstructorConstraint();
        Map<AcademicDegree, Integer> masterLimits = new EnumMap<>(AcademicDegree.class);
        masterLimits.put(AcademicDegree.ASSOCIATE_PROFESSOR, 5);
        masterLimits.put(AcademicDegree.PROFESSOR, 7);
        masterLimits.put(AcademicDegree.DOCTOR_OF_SCIENCE, 5);
        masterLimits.put(AcademicDegree.DOCTOR, 5);
        constraint.setMaxStudentsPerDegree(masterLimits);
        log.info("InstructorConstraint init masterInstructorConstraint {}", constraint.getMaxStudentsPerDegree());
        return constraint;
    }

    /**
     * Tạo constraint cho Tiến sĩ:
     * - tối đa 2 người hướng dẫn
     * - Bắt buộc có 1 người hướng dẫn trong trường
     * - giới hạn số nghiên cứu sinh trên mỗi học hàm:
     * * ASSOCIATE_PROFESSOR: 3
     * * PROFESSOR:           5
     * * DOCTOR_OF_SCIENCE:   4
     */
    public InstructorConstraint initDoctoralInstructorConstraint() {
        InstructorConstraint constraint = new InstructorConstraint();
        // Xóa các trường không còn trong domain
        Map<AcademicDegree, Integer> doctoralLimits = new EnumMap<>(AcademicDegree.class);
        doctoralLimits.put(AcademicDegree.PROFESSOR, 7);
        doctoralLimits.put(AcademicDegree.ASSOCIATE_PROFESSOR, 5);
        doctoralLimits.put(AcademicDegree.DOCTOR_OF_SCIENCE, 5);
        doctoralLimits.put(AcademicDegree.DOCTOR, 3);
        constraint.setMaxStudentsPerDegree(doctoralLimits);
        return constraint;
    }
}
