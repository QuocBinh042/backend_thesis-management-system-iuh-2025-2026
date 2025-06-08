package vn.fit.iuh.thesis_service.services.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import vn.fit.iuh.thesis_service.domain.Department;
import vn.fit.iuh.thesis_service.dtos.request.DepartmentRequest;
import vn.fit.iuh.thesis_service.dtos.response.DepartmentResponse;
import vn.fit.iuh.thesis_service.dtos.response.PaginationResponse;
import vn.fit.iuh.thesis_service.mappers.DepartmentMapper;
import vn.fit.iuh.thesis_service.repositories.DepartmentRepository;
import vn.fit.iuh.thesis_service.services.DepartmentService;
import vn.fit.iuh.thesis_service.services.PaginationService;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file DepartmentServiceImpl.java
 * @date 6/8/2025 4:53 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Service
@RequiredArgsConstructor
public class DepartmentServiceImpl implements DepartmentService {
    private final DepartmentRepository departmentRepository;
    private final DepartmentMapper departmentMapper;
    private final PaginationService paginationService;

    @Override
    public DepartmentResponse create(DepartmentRequest request) {
        Department entity = departmentMapper.toEntity(request);
        return departmentMapper.toResponse(departmentRepository.save(entity));
    }

    @Override
    public DepartmentResponse update(String id, DepartmentRequest request) {
        Department entity = departmentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Department not found"));
        Department updated = departmentMapper.toEntity(request);
        updated.setDepartmentId(id);
        return departmentMapper.toResponse(departmentRepository.save(updated));
    }

    @Override
    public void delete(String id) {
        departmentRepository.deleteById(id);
    }

    @Override
    public DepartmentResponse findById(String id) {
        return departmentRepository.findById(id)
                .map(departmentMapper::toResponse)
                .orElseThrow(() -> new RuntimeException("Department not found"));
    }

    @Override
    public PaginationResponse<DepartmentResponse> findAll(int page, int pageSize) {
        Pageable pageable = paginationService.createPageable(page, pageSize);
        Page<DepartmentResponse> departmentPage = departmentRepository.findAll(pageable)
                .map(departmentMapper::toResponse);
        return paginationService.paginate(departmentPage);
    }
}
