package vn.fit.iuh.thesis_service.configurations.initializers;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import vn.fit.iuh.thesis_service.domain.Student;
import vn.fit.iuh.thesis_service.repositories.StudentRepository;

import java.util.List;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file StudentInitializer.java
 * @date 6/11/2025 3:11 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class StudentInitializer {

    private final StudentRepository studentRepository;

    public void initStudents() {
        if (studentRepository.count() > 0) {
            log.info("Students already initialized");
            return;
        }

        log.info("Initializing students...");
        List<Student> students = List.of(
            Student.builder()
                .userId("STU001")
                .classGroupId("IT01-K45")
                .majorId("IT01")
                .cohortId("cohort-master-research-2025")
                .build(),
            Student.builder()
                .userId("STU002")
                .classGroupId("IT02-K45")
                .majorId("IT02")
                .cohortId("cohort-master-application-2025")
                .build(),
            Student.builder()
                .userId("STU003")
                .classGroupId("CS01-K45")
                .majorId("CS01")
                .cohortId("cohort-master-research-2025")
                .build(),
            Student.builder()
                .userId("STU004")
                .classGroupId("SE01-K45")
                .majorId("SE01")
                .cohortId("cohort-master-application-2025")
                .build()
        );

        studentRepository.saveAll(students);
        log.info("Initialized {} students", students.size());
    }
} 