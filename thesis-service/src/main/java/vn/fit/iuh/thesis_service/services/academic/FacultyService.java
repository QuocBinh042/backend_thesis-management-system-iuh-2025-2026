package vn.fit.iuh.thesis_service.services.academic;

import vn.fit.iuh.thesis_service.dtos.request.academic.FacultyFindByNameRequest;
import vn.fit.iuh.thesis_service.dtos.request.academic.FacultyRequest;
import vn.fit.iuh.thesis_service.dtos.response.academic.FacultyFindByNameResponse;
import vn.fit.iuh.thesis_service.dtos.response.academic.FacultyResponse;
import vn.fit.iuh.thesis_service.dtos.response.academic.FacultySelectOptionsResponse;
import vn.fit.iuh.thesis_service.dtos.response.common.DeleteResponse;
import vn.fit.iuh.thesis_service.dtos.response.common.PaginationResponse;

import java.util.List;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file FacultyService.java
 * @date 6/12/2025 3:11 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
public interface FacultyService {
    FacultyResponse create(FacultyRequest request);
    FacultyResponse update(String id, FacultyRequest request);
    DeleteResponse delete(String id);
    FacultyResponse findById(String id);
    PaginationResponse<FacultyResponse> findAll(int page, int pageSize);
    FacultyFindByNameResponse findByName(FacultyFindByNameRequest facultyFindByNameRequest);
    PaginationResponse<FacultyResponse> search(Boolean isActive, String keyword, int page, int pageSize);
    List<FacultySelectOptionsResponse> findSelectOptions();
}