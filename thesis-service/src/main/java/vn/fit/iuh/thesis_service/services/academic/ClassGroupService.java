package vn.fit.iuh.thesis_service.services.academic;

import vn.fit.iuh.thesis_service.dtos.request.academic.ClassGroupFindByCodeRequest;
import vn.fit.iuh.thesis_service.dtos.request.academic.ClassGroupFindByCohortIdAndMajorIdRequest;
import vn.fit.iuh.thesis_service.dtos.request.academic.ClassGroupFindByCohortIdRequest;
import vn.fit.iuh.thesis_service.dtos.request.academic.ClassGroupRequest;
import vn.fit.iuh.thesis_service.dtos.response.academic.*;

import java.util.List;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file ClassGroupService.java
 * @date 6/11/2025 3:11 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
public interface ClassGroupService {
    ClassGroupResponse create(ClassGroupRequest request);

    ClassGroupResponse update(String id, ClassGroupRequest request);

    void delete(String id);

    ClassGroupResponse findById(String id);

    ClassGroupResponse findByCode(String code);

    PaginationResponse<ClassGroupResponse> findAll(int page, int pageSize);

    PaginationResponse<ClassGroupResponse> findByCohortId(String cohortId, int page, int pageSize);

    PaginationResponse<ClassGroupResponse> findByMajorId(String majorId, int page, int pageSize);

    PaginationResponse<ClassGroupResponse> findByIsActive(Boolean isActive, int page, int pageSize);

    PaginationResponse<ClassGroupResponse> search(String keyword, int page, int pageSize);

    ClassGroupFindByCodeResponse findByCode(ClassGroupFindByCodeRequest classGroupFindByCodeRequest);

    List<ClassGroupFindByMajorIdResponse> findAllByMajorId(String majorId);

    List<ClassGroupFindByCohortIdResponse> findAllByCohortId(ClassGroupFindByCohortIdRequest classGroupFindByCohortIdRequest);

    List<ClassGroupFindByCohortIdAndMajorIdResponse> findClassGroupsByCohortIdAndMajorId(
            ClassGroupFindByCohortIdAndMajorIdRequest request
    );
}
