package vn.fit.iuh.thesis_service.dtos.response.academic;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file PaginationResponse.java
 * @date 6/4/2025 11:18 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

import java.util.List;
@Data
@AllArgsConstructor
@Builder
public class PaginationResponse<T> {
    private List<T> items;
    private long totalElements;
    private int totalPages;
    private int currentPage;
    private int pageSize;
}