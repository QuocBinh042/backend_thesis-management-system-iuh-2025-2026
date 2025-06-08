package vn.fit.iuh.thesis_service.configurations.initializers;

import org.springframework.stereotype.Component;
import vn.fit.iuh.thesis_service.constants.enums.AcademicDegree;
import vn.fit.iuh.thesis_service.domain.value.SupervisorConstraint;

import java.util.EnumMap;
import java.util.Map;
/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file SupervisorConstraintInitializer.java
 * @date 6/8/2025 2:58 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Component
public class SupervisorConstraintInitializer {

    public SupervisorConstraint initMasterSupervisorConstraint() {
        return createSupervisorConstraint(
                2,
                true,
                new StudentLimitConfig(AcademicDegree.ASSOCIATE_PROFESSOR, 15, 0),
                new StudentLimitConfig(AcademicDegree.PROFESSOR, 20, 0),
                new StudentLimitConfig(AcademicDegree.DOCTOR, 10, 0)
        );
    }

    public SupervisorConstraint initDoctoralSupervisorConstraint() {
        return createSupervisorConstraint(
                2,
                true,
                new StudentLimitConfig(AcademicDegree.ASSOCIATE_PROFESSOR, 0, 3),
                new StudentLimitConfig(AcademicDegree.PROFESSOR, 0, 5),
                new StudentLimitConfig(AcademicDegree.DOCTOR_OF_SCIENCE, 0, 4)
        );
    }

    private SupervisorConstraint createSupervisorConstraint(
            int maxSupervisorsPerStudent,
            boolean externalSupervisorRequired,
            StudentLimitConfig... studentLimits) {

        SupervisorConstraint constraint = new SupervisorConstraint();
        constraint.setMaxSupervisorsPerStudent(maxSupervisorsPerStudent);
        constraint.setExternalSupervisorRequired(externalSupervisorRequired);

        Map<AcademicDegree, SupervisorConstraint.StudentLimit> limitsMap = new EnumMap<>(AcademicDegree.class);

        for (StudentLimitConfig config : studentLimits) {
            SupervisorConstraint.StudentLimit limit = new SupervisorConstraint.StudentLimit();
            limit.setMasterMax(config.masterMax());
            limit.setDoctoralMax(config.doctoralMax());
            limitsMap.put(config.degree(), limit);
        }

        constraint.setMaxStudentsPerDegree(limitsMap);
        return constraint;
    }

    // Configuration record for student limits
    private record StudentLimitConfig(
            AcademicDegree degree,
            int masterMax,
            int doctoralMax
    ) {}
}
