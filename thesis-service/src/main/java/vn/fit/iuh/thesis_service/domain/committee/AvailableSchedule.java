package vn.fit.iuh.thesis_service.domain.committee;

import lombok.*;
import vn.fit.iuh.thesis_service.constants.enums.TimeSlot;

import java.time.LocalDate;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file AvailableSchedule.java
 * @date 12/1/2025
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
@EqualsAndHashCode
public class AvailableSchedule {
    private LocalDate date;
    private TimeSlot timeSlot;
}

