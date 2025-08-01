package vn.fit.iuh.thesis_service.dtos.request.evaluation;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file CriteriaItemRequest.java
 * @date 8/1/2025 9:18 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CriteriaItemRequest {

    @NotNull(message = "Weight is required")
    private Double weight;

    private Boolean isRequired = false;

    private Integer displayOrder;
}