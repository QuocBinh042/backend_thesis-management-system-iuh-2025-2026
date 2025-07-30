package vn.fit.iuh.thesis_service.services;

import vn.fit.iuh.thesis_service.dtos.request.MajorFindByFacultyIdRequest;
import vn.fit.iuh.thesis_service.dtos.request.MajorRequest;
import vn.fit.iuh.thesis_service.dtos.response.MajorFindByFacultyIdResponse;
import vn.fit.iuh.thesis_service.dtos.response.MajorResponse;
import vn.fit.iuh.thesis_service.dtos.response.PaginationResponse;

import java.util.List;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file MajorService.java
 * @date 6/11/2025 3:11 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
public interface MajorService {
    MajorResponse create(MajorRequest request);
    
    MajorResponse update(String id, MajorRequest request);
    
    void delete(String id);
    
    MajorResponse findById(String id);
    
    MajorResponse findByCode(String code);
    
    PaginationResponse<MajorResponse> findAll(int page, int pageSize);
    
    PaginationResponse<MajorResponse> findByFacultyId(String facultyId, int page, int pageSize);
    
    PaginationResponse<MajorResponse> findByIsActive(Boolean isActive, int page, int pageSize);

    PaginationResponse<MajorResponse> search(String keyword, int page, int pageSize);

    List<MajorFindByFacultyIdResponse> findByFacultyId(String majorFindByFacultyIdRequest);

    List<MajorFindByFacultyIdResponse> findAllByFacultyId(String majorFindByFacultyIdRequest);

    PaginationResponse<MajorResponse> search(Boolean isActive, String keyword, String facultyId, String facultyCode, int page, int pageSize);

    List<MajorResponse> findByCodeOrName(String keyword);

}
