package vn.fit.iuh.thesis_service.configurations.initializers;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import vn.fit.iuh.thesis_service.domain.InstituteStaff;
import vn.fit.iuh.thesis_service.repositories.InstituteStaffRepository;

import java.util.List;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file InstituteStaffInitializer.java
 * @date 6/11/2025 3:11 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class InstituteStaffInitializer {

    private final InstituteStaffRepository instituteStaffRepository;

    public void initInstituteStaff() {
        if (instituteStaffRepository.count() > 0) {
            log.info("Institute staff already initialized");
            return;
        }

        log.info("Initializing institute staff...");
        List<InstituteStaff> staff = List.of(
            InstituteStaff.builder()
                .userId("INST001")
                .instituteName("Institute of Information Technology")
                .build(),
            InstituteStaff.builder()
                .userId("INST002")
                .instituteName("Institute of Applied Sciences")
                .build(),
            InstituteStaff.builder()
                .userId("INST003")
                .instituteName("Institute of Computer Science")
                .build()
        );

        instituteStaffRepository.saveAll(staff);
        log.info("Initialized {} institute staff", staff.size());
    }
} 