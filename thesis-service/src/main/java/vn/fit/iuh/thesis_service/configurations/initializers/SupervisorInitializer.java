package vn.fit.iuh.thesis_service.configurations.initializers;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import vn.fit.iuh.thesis_service.constants.enums.AcademicDegree;
import vn.fit.iuh.thesis_service.domain.Supervisor;
import vn.fit.iuh.thesis_service.repositories.SupervisorRepository;

import java.util.List;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file SupervisorInitializer.java
 * @date 6/11/2025 8:00 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class SupervisorInitializer {

    private final SupervisorRepository supervisorRepository;

    public void initSupervisors() {
        if (supervisorRepository.count() > 0) {
            log.info("Supervisors already initialized");
            return;
        }

        log.info("Initializing supervisors...");

        List<Supervisor> supervisors = List.of(
                Supervisor.builder()
                        .userId("0199900137")
                        .degrees(List.of(AcademicDegree.DOCTOR))
                        .isInternal(true)
                        .isApproved(true)
                        .currentStudentCount(0)
                        .currentStudentIds(List.of())
                        .build(),

                Supervisor.builder()
                        .userId("01028018")
                        .degrees(List.of(AcademicDegree.DOCTOR))
                        .isInternal(true)
                        .isApproved(true)
                        .currentStudentCount(0)
                        .currentStudentIds(List.of())
                        .build(),

                Supervisor.builder()
                        .userId("01019002")
                        .degrees(List.of(AcademicDegree.ASSOCIATE_PROFESSOR, AcademicDegree.DOCTOR))
                        .isInternal(true)
                        .isApproved(true)
                        .currentStudentCount(0)
                        .currentStudentIds(List.of())
                        .build()
        );

        supervisorRepository.saveAll(supervisors);

        log.info("Initialized {} supervisors", supervisors.size());
    }
}
