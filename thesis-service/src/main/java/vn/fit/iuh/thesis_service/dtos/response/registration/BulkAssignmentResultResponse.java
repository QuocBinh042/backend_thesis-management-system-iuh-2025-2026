package vn.fit.iuh.thesis_service.dtos.response.registration;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file BulkAssignmentResultResponse.java
 * @date 10/23/2025
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BulkAssignmentResultResponse {
    private int totalRequested;
    private int successCount;
    private int failedCount;
    
    @Builder.Default
    private List<AssignmentResultResponse> results = new ArrayList<>();
    
    @Builder.Default
    private Map<String, String> errors = new HashMap<>();

    public void addResult(AssignmentResultResponse result) {
        this.results.add(result);
        if (result.isSuccess()) {
            this.successCount++;
        } else {
            this.failedCount++;
            this.errors.put(result.getStudentId(), result.getMessage());
        }
    }
}

