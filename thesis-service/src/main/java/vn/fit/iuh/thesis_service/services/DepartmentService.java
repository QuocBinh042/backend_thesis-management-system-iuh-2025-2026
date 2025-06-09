package vn.fit.iuh.thesis_service.services;

import vn.fit.iuh.thesis_service.dtos.request.DepartmentRequest;
import vn.fit.iuh.thesis_service.dtos.response.DepartmentResponse;
import vn.fit.iuh.thesis_service.dtos.response.PaginationResponse;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file DepartmentService.java
 * @date 6/8/2025 4:49 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */

/**
 * Service cho nghiệp vụ quản lý khoa.
 */
public interface DepartmentService {

    DepartmentResponse create(DepartmentRequest request);

    DepartmentResponse update(String id, DepartmentRequest request);

    void delete(String id);

    DepartmentResponse findById(String id);

    PaginationResponse<DepartmentResponse> findAll(int page, int pageSize);
}
