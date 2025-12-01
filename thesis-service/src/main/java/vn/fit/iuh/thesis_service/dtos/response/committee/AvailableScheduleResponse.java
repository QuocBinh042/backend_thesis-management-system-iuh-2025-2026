package vn.fit.iuh.thesis_service.dtos.response.committee;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import vn.fit.iuh.thesis_service.constants.enums.TimeSlot;

import java.time.LocalDate;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file AvailableScheduleResponse.java
 * @date 12/1/2025
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AvailableScheduleResponse {
    private LocalDate date;
    private TimeSlot timeSlot;
}

