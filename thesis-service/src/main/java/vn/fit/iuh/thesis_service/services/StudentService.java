package vn.fit.iuh.thesis_service.services;

import vn.fit.iuh.thesis_service.dtos.request.StudentRequest;
import vn.fit.iuh.thesis_service.dtos.response.PaginationResponse;
import vn.fit.iuh.thesis_service.dtos.response.StudentResponse;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file StudentService.java
 * @date 6/8/2025 4:49 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */


public interface StudentService {

    StudentResponse create(StudentRequest request);


    StudentResponse update(String id, StudentRequest request);


    void delete(String id);

    StudentResponse findById(String id);


    PaginationResponse<StudentResponse> findAll(int page, int pageSize);

    PaginationResponse<StudentResponse> findByDepartmentId(String departmentId, int page, int pageSize);

    PaginationResponse<StudentResponse> findByCohortId(String cohortId, int page, int pageSize);
}
