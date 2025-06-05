package vn.fit.iuh.thesis_service.domain;

import vn.fit.iuh.thesis_service.constants.enums.StageKey;

import java.time.LocalDate;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file ProgramStrategy.java
 * @date 6/4/2025 12:13 AM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
public interface ProgramStrategy {
    ProgramConfigVersion getVersionAt(LocalDate date, Program program);
    StageConfig getMilestone(Program program, StageKey stage, LocalDate date);
    CommitteeRules getCommitteeRules(Program program, LocalDate date);
}
