package vn.fit.iuh.thesis_service.domain.value;

import lombok.Builder;
import lombok.Data;
import vn.fit.iuh.thesis_service.constants.enums.DegreeLevel;
import org.springframework.data.mongodb.core.mapping.Field;

import java.time.LocalDate;
import java.util.List;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file StageConfig.java
 * @date 6/4/2025 12:07 AM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Data
@Builder
public class StageConfig {
    private String label;
    @Field(name = "start_date")
    private LocalDate startDate;
    @Field(name = "end_date")
    private LocalDate endDate;
    @Field(name = "required")
    private boolean required;
    @Field(name = "applies_to")
    private List<DegreeLevel> appliesTo;
}
