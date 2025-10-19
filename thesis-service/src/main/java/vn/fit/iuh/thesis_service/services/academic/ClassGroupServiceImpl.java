package vn.fit.iuh.thesis_service.services.academic;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.fit.iuh.thesis_service.domain.academic.ClassGroup;
import vn.fit.iuh.thesis_service.dtos.request.academic.*;
import vn.fit.iuh.thesis_service.dtos.response.academic.*;
import vn.fit.iuh.thesis_service.dtos.response.common.PaginationResponse;
import vn.fit.iuh.thesis_service.exceptions.DuplicateResourceException;
import vn.fit.iuh.thesis_service.exceptions.NotFoundException;
import vn.fit.iuh.thesis_service.exceptions.ResourceNotFoundException;
import vn.fit.iuh.thesis_service.mappers.academic.ClassGroupMapper;
import vn.fit.iuh.thesis_service.repositories.academic.ClassGroupRepository;
import vn.fit.iuh.thesis_service.services.PaginationService;

import java.util.*;
import java.util.stream.Collectors;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file ClassGroupServiceImpl.java
 * @date 6/11/2025 3:06 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ClassGroupServiceImpl implements ClassGroupService {
    private final ClassGroupRepository classGroupRepository;
    private final ClassGroupMapper classGroupMapper;
    private final PaginationService paginationService;
    @Override
    public ClassGroupResponse create(ClassGroupRequest request) {
        log.info("Creating new class group with code: {}", request.getCode());

        if (classGroupRepository.findByCode(request.getCode()) != null) {
            throw new DuplicateResourceException("ClassGroup", "code", request.getCode());
        }

        ClassGroup classGroup = classGroupMapper.toEntity(request);
        classGroup = classGroupRepository.save(classGroup);

        return classGroupMapper.toResponse(classGroup);
    }

    @Override
    public ClassGroupResponse update(String id, ClassGroupRequest request) {
        log.info("Updating class group with id: {}", id);

        ClassGroup classGroup = classGroupRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("ClassGroup", "id", id));

        ClassGroup existingWithCode = classGroupRepository.findByCode(request.getCode());
        if (existingWithCode != null && !existingWithCode.getId().equals(id)) {
            throw new DuplicateResourceException("ClassGroup", "code", request.getCode());
        }

        classGroupMapper.updateEntity(classGroup, request);
        classGroup = classGroupRepository.save(classGroup);

        return classGroupMapper.toResponse(classGroup);
    }

    @Override
    public void delete(String id) {
        log.info("Deleting class group with id: {}", id);

        if (!classGroupRepository.existsById(id)) {
            throw new ResourceNotFoundException("ClassGroup", "id", id);
        }

        classGroupRepository.deleteById(id);
    }

    @Override
    public ClassGroupResponse findById(String id) {
        log.info("Finding class group with id: {}", id);

        ClassGroup classGroup = classGroupRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("ClassGroup", "id", id));

        return classGroupMapper.toResponse(classGroup);
    }

    @Override
    public ClassGroupResponse findByCode(String code) {

        ClassGroup classGroup = classGroupRepository.findByCode(code);
        if (classGroup == null) {
            throw new ResourceNotFoundException("ClassGroup", "code", code);
        }
        log.info("Finding class group with code: {}", classGroup.getName());

        return classGroupMapper.toResponse(classGroup);
    }

    @Override
    public PaginationResponse<ClassGroupResponse> findAll(int page, int pageSize) {
        log.info("Finding all class groups with page: {}, size: {}", page, pageSize);
        Pageable pageable = paginationService.createPageable(page, pageSize);
        Page<ClassGroup> classGroups = classGroupRepository.findAll(pageable);
        return paginationService.paginate(classGroups.map(classGroupMapper::toResponse));
    }

    @Override
    public PaginationResponse<ClassGroupResponse> findByCohortId(String cohortId, int page, int pageSize) {
        log.info("Finding class groups for cohort: {} with page: {}, size: {}", cohortId, page, pageSize);
        Pageable pageable = paginationService.createPageable(page, pageSize);
        Page<ClassGroup> classGroups = classGroupRepository.findByCohortId(cohortId, pageable);
        return paginationService.paginate(classGroups.map(classGroupMapper::toResponse));
    }

    @Override
    public PaginationResponse<ClassGroupResponse> findByMajorId(String majorId, int page, int pageSize) {
        log.info("Finding class groups for major: {} with page: {}, size: {}", majorId, page, pageSize);
        Pageable pageable = paginationService.createPageable(page, pageSize);
        Page<ClassGroup> classGroups = classGroupRepository.findByMajorId(majorId, pageable);
        return paginationService.paginate(classGroups.map(classGroupMapper::toResponse));
    }

    @Override
    public PaginationResponse<ClassGroupResponse> findByActive(Boolean active, int page, int pageSize) {
        log.info("Finding class groups with active: {} with page: {}, size: {}", active, page, pageSize);
        Pageable pageable = paginationService.createPageable(page, pageSize);
        Page<ClassGroup> classGroups = classGroupRepository.findByActive(active, pageable);
        return paginationService.paginate(classGroups.map(classGroupMapper::toResponse));
    }

    @Override
    public PaginationResponse<ClassGroupResponse> search(String keyword, int page, int pageSize) {
        log.info("Searching class groups with keyword: {} with page: {}, size: {}", keyword, page, pageSize);
        Pageable pageable = paginationService.createPageable(page, pageSize);
        Page<ClassGroup> classGroups = classGroupRepository.search(keyword, pageable);
        return paginationService.paginate(classGroups.map(classGroupMapper::toResponse));
    }

    @Override
    public ClassGroupFindByCodeResponse findByCode(ClassGroupFindByCodeRequest classGroupFindByCodeRequest) {
        String code = classGroupFindByCodeRequest.getCode().trim();
        ClassGroup classGroup = classGroupRepository.findByCode(code);
        return classGroupMapper.toFindByCodeResponse(classGroup);
    }

    @Override
    public List<ClassGroupFindByMajorIdResponse> findAllByMajorId(String majorId) {
        List<ClassGroup> classGroupList = classGroupRepository.findAllByMajorIdAndActive(majorId, true);
        if (classGroupList.isEmpty()) {
            throw new ResourceNotFoundException("ClassGroup", "majorId", majorId);
        }
        return classGroupList.stream()
                .map(classGroupMapper::toFindByMajorId)
                .collect(Collectors.toList());
    }

    @Override
    public List<ClassGroupFindByCohortIdResponse> findAllByCohortId(ClassGroupFindByCohortIdRequest classGroupFindByCohortIdRequest) {

        List<ClassGroup> classGroupList = classGroupRepository.findAllByCohortId(classGroupFindByCohortIdRequest.getCohortCode());
        if (classGroupList.isEmpty()) {
            throw new ResourceNotFoundException("ClassGroup", "cohortId", classGroupFindByCohortIdRequest.getCohortCode());
        }

        return classGroupList.stream()
                .filter(classGroup -> classGroup.getMajorId().equals(classGroupFindByCohortIdRequest.getMajorCode()))
                .map(classGroup -> ClassGroupFindByCohortIdResponse.builder()
                        .id(classGroup.getId())
                        .code(classGroup.getCode())
                        .name(classGroup.getName())
                        .cohortId(classGroup.getCohortId())
                        .majorId(classGroup.getMajorId())
                        .active(classGroup.getActive())
                        .build())
                .collect(Collectors.toList());
    }

    @Override
    public List<ClassGroupFindByCohortIdAndMajorIdResponse> findClassGroupsByCohortIdAndMajorId(ClassGroupFindByCohortIdAndMajorIdRequest request) {
        List<ClassGroup> classGroups = classGroupRepository.findAllByCohortIdAndMajorId(
                request.getCohortId()
                , request.getMajorId()
        );
        log.info("Finding class groups for cohortId: {} and majorId: {}", request.getCohortId(), request.getMajorId());
        if (classGroups.isEmpty()) {
            log.warn("No class groups found for cohortId: {} and majorId: {}", request.getCohortId(), request.getMajorId());
            throw new NotFoundException("Không tìm thấy nhóm lớp nào cho khóa học và chuyên ngành đã chọn");
        }
        return classGroupMapper.toFindByCohortIdAndMajorIdResponses(classGroups);
    }

    @Override
    @Transactional(readOnly = true)
    public PaginationResponse<ClassGroupDetailResponse> findByFilter(ClassGroupFilterRequest request, int page, int pageSize) {
        try {
            log.info("[FIND-CLASS-GROUPS-BY-FILTER] keyword={}, majorId={}, cohortId={}, page={}, pageSize={}",
                    request.getKeyword(), request.getMajorId(), request.getCohortId(), page, pageSize);

            List<ClassGroup> filteredClassGroups;
            if (request.getKeyword() != null && !request.getKeyword().trim().isEmpty()) {
                filteredClassGroups = classGroupRepository.findAllByCohortIdAndMajorIdAndKeyword(
                    request.getCohortId(), 
                    request.getMajorId(), 
                    request.getKeyword().trim()
                );
            } else {
                filteredClassGroups = classGroupRepository.findAllByCohortIdAndMajorId(
                    request.getCohortId(), 
                    request.getMajorId()
                );
            }
            
            if (filteredClassGroups.isEmpty()) {
                log.info("[FIND-CLASS-GROUPS-BY-FILTER] No class groups found for filters");
                return paginationService.paginate(Collections.emptyList(), page, pageSize);
            }

            log.info("[FIND-CLASS-GROUPS-BY-FILTER] Found {} class groups matching filters", filteredClassGroups.size());

            PaginationResponse<ClassGroup> paginatedClassGroups = paginationService.paginate(filteredClassGroups, page, pageSize);
            List<ClassGroup> pageContent = paginatedClassGroups.getItems();

            List<ClassGroupDetailResponse> mappedContent = classGroupMapper.toDetailResponses(pageContent);

            PaginationResponse<ClassGroupDetailResponse> response = new PaginationResponse<>(
                    mappedContent,
                    paginatedClassGroups.getTotalElements(),
                    paginatedClassGroups.getTotalPages(),
                    paginatedClassGroups.getCurrentPage(),
                    paginatedClassGroups.getPageSize()
            );

            log.info("[FIND-CLASS-GROUPS-BY-FILTER] Successfully retrieved filtered class groups, totalElements={}, totalPages={}, currentPage={}",
                    response.getTotalElements(), response.getTotalPages(), response.getCurrentPage());

            return response;

        } catch (Exception e) {
            log.error("[FIND-CLASS-GROUPS-BY-FILTER] Failed to retrieve filtered class groups, error={}", e.getMessage());
            throw new RuntimeException("Không thể lấy danh sách nhóm lớp theo bộ lọc", e);
        }
    }


}
