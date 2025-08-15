package vn.fit.iuh.thesis_service.dtos.response.evaluation;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file CriteriaItemResponse.java
 * @date 8/1/2025 9:17 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class CriteriaItemResponse {

    private String id;
    private Double weight;
    private Boolean isRequired;
    private Integer displayOrder;
}
