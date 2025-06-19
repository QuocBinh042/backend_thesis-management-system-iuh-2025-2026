package vn.fit.iuh.thesis_service.services.impl;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file PaginationServiceImpl.java
 * @date 6/4/2025 11:17 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import vn.fit.iuh.thesis_service.dtos.response.PaginationResponse;
import vn.fit.iuh.thesis_service.services.PaginationService;

import java.util.List;

@Service
public class PaginationServiceImpl implements PaginationService {

    @Override
    public  <T> PaginationResponse<T> paginate(List<T> items, int page, int pageSize) {
        int totalItems = items.size();
        int totalPages = (int) Math.ceil((double) totalItems / pageSize);

        if (page > totalPages) {
            page = totalPages;
        }

        int fromIndex = Math.min((page - 1) * pageSize, totalItems);
        int toIndex = Math.min(page * pageSize, totalItems);

        List<T> paginatedItems = items.subList(fromIndex, toIndex);

        return new PaginationResponse<>(paginatedItems, totalItems, totalPages, page, pageSize);
    }

    @Override
    public <T> PaginationResponse<T> paginate(Page<T> page) {
        return new PaginationResponse<>(page.getContent(), page.getTotalElements(), page.getTotalPages(), page.getNumber() + 1, page.getSize());
    }

    @Override
    public  Pageable createPageable(int page, int pageSize) {
        return PageRequest.of(page - 1, pageSize);
    }
}