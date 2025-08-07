package vn.fit.iuh.thesis_service.services;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file PaginationService.java
 * @date 6/4/2025 11:16 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import vn.fit.iuh.thesis_service.dtos.response.academic.PaginationResponse;

import java.util.List;

public interface PaginationService {
    <T> PaginationResponse<T> paginate(List<T> items, int page, int pageSize);

    <T> PaginationResponse<T> paginate(Page<T> page);

    Pageable createPageable(int page, int pageSize);
}
