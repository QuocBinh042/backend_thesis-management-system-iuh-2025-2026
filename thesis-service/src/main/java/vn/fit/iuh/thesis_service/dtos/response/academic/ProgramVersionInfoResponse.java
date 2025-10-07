package vn.fit.iuh.thesis_service.dtos.response.academic;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file ProgramVersionInfoResponse.java
 * @date 10/04/2025 10:43 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProgramVersionInfoResponse {
    private String programVersionId;
    private Map<String, StageTimingResponse> stageTimings = new LinkedHashMap<>();
}
