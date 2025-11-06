package vn.fit.iuh.thesis_service.dtos.response.committee;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file PeriodStudentResultsResponse.java
 * @date 11/6/2025 7:30 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PeriodStudentResultsResponse {
    private String periodId;
    private String periodName;
    private int totalStudents;
    private int passedCount;
    private int failedCount;
    private int pendingCount;
    private List<StudentResultSummary> passedStudents;
    private List<StudentResultSummary> failedStudents;
    private List<StudentResultSummary> pendingStudents;
}

