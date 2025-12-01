package vn.fit.iuh.thesis_service.dtos.request.committee;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import vn.fit.iuh.thesis_service.constants.enums.DecisionType;

import java.time.LocalDate;
import java.time.Instant;
import java.util.List;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file DecisionRequest.java
 * @date 8/1/2025 7:30 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DecisionRequest {
    @NotBlank(message = "Period ID is required")
    private String periodId;

    @NotBlank(message = "Decision number is required")
    private String decisionNumber;

    @NotNull(message = "Decision type is required")
    private DecisionType decisionType;

    @NotNull(message = "Decision date is required")
    private LocalDate decisionDate;

    @NotBlank(message = "Issued by is required")
    private String issuedBy;

    private String evidence;

    private String content;

    private Instant createdAt = Instant.now();
    
    /**
     * List of student IDs who passed (for RESULT and ASSIGNMENT decision types)
     */
    @JsonProperty("passedStudents")
    private List<String> passedStudentIds;
}
