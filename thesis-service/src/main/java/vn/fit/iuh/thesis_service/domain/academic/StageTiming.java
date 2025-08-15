package vn.fit.iuh.thesis_service.domain.academic;

import lombok.*;
import org.springframework.data.mongodb.core.mapping.Field;
import vn.fit.iuh.thesis_service.constants.enums.MilestoneStatus;

import java.time.LocalDate;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file StageTiming.java
 * @date 6/22/2025 2:12 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class StageTiming {
    private String label;
    @Field(name = "start_date")
    private LocalDate startDate;
    @Field(name = "end_date")
    private LocalDate endDate;
    private MilestoneStatus status;
    private String note;
}