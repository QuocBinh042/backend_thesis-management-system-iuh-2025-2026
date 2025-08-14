package vn.fit.iuh.thesis_service.services;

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
import vn.fit.iuh.thesis_service.dtos.response.academic.PaginationResponse;

import java.util.Collections;
import java.util.List;

@Service
public class PaginationServiceImpl implements PaginationService {

    @Override
    public <T> PaginationResponse<T> paginate(List<T> items, int page, int pageSize) {
        int totalItems = items.size();

        if (totalItems == 0) {
            return new PaginationResponse<>(Collections.emptyList(), 0, 0, 1, pageSize);
        }

        if (pageSize <= 0) {
            return new PaginationResponse<>(items, totalItems, 1, 1, totalItems);
        }

        int totalPages = (int) Math.ceil((double) totalItems / pageSize);
        int pageNumber = Math.max(1, Math.min(page, totalPages));
        int fromIndex = (pageNumber - 1) * pageSize;
        int toIndex = Math.min(fromIndex + pageSize, totalItems);

        if (fromIndex >= totalItems) {
            return new PaginationResponse<>(Collections.emptyList(), totalItems, totalPages, page, pageSize);
        }

        List<T> slice = items.subList(fromIndex, toIndex);
        return new PaginationResponse<>(slice, totalItems, totalPages, pageNumber, pageSize);
    }

    @Override
    public <T> PaginationResponse<T> paginate(Page<T> page) {
        List<T> content = page.getContent();
        long totalItems = page.getTotalElements();
        int totalPages = page.getTotalPages();
        int pageNumber = page.getNumber() + 1;
        int effectiveSize = page.getSize();

        if (totalItems == 0) {
            return new PaginationResponse<>(Collections.emptyList(), 0, 0, 1, effectiveSize);
        }

        return new PaginationResponse<>(content, totalItems, totalPages, pageNumber, effectiveSize);
    }

    @Override
    public Pageable createPageable(int page, int pageSize) {
        if (pageSize <= 0) {
            return Pageable.unpaged();
        }
        int pageIndex = Math.max(0, page - 1);
        return PageRequest.of(pageIndex, pageSize);
    }
}

