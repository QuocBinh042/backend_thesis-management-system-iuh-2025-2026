package vn.fit.iuh.thesis_service.domain.academic;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.*;
import org.springframework.data.mongodb.core.mapping.Field;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file ProgramVersionInfo.java
 * @date 10/04/2025 10:43 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Builder
public class ProgramVersionInfo {
    @NotBlank(message = "ID phiên bản chương trình không được để trống")
    @Field(name = "program_version_id")
    private String programVersionId;

    @Valid
    @Field(name = "stage_timings")
    private Map<String, StageTiming> stageTimings = new LinkedHashMap<>();
}
