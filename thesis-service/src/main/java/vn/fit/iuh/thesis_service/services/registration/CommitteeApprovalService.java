package vn.fit.iuh.thesis_service.services.registration;

import vn.fit.iuh.thesis_service.dtos.request.registration.CommitteeApprovalCreateRequest;
import vn.fit.iuh.thesis_service.dtos.response.common.PaginationResponse;
import vn.fit.iuh.thesis_service.dtos.response.registration.CommitteeApprovalResponse;

import java.util.List;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file CommitteeApprovalService.java
 * @date 10/24/2025 12:00 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
public interface CommitteeApprovalService {
    CommitteeApprovalResponse create(CommitteeApprovalCreateRequest request);
    
    CommitteeApprovalResponse update(String id, CommitteeApprovalCreateRequest request);
    
    void delete(String id);
    
    CommitteeApprovalResponse findById(String id);
    
    PaginationResponse<CommitteeApprovalResponse> findAll(int page, int pageSize);
    
    List<CommitteeApprovalResponse> findByStudentId(String studentId);
    
    List<CommitteeApprovalResponse> findByPeriodId(String periodId);
}

