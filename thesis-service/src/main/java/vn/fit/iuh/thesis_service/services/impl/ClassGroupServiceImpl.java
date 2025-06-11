package vn.fit.iuh.thesis_service.services.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import vn.fit.iuh.thesis_service.domain.ClassGroup;
import vn.fit.iuh.thesis_service.dtos.request.ClassGroupRequest;
import vn.fit.iuh.thesis_service.dtos.response.ClassGroupResponse;
import vn.fit.iuh.thesis_service.exceptions.ResourceNotFoundException;
import vn.fit.iuh.thesis_service.mappers.ClassGroupMapper;
import vn.fit.iuh.thesis_service.repositories.ClassGroupRepository;
import vn.fit.iuh.thesis_service.services.ClassGroupService;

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

    @Override
    public ClassGroupResponse create(ClassGroupRequest request) {
        log.info("Creating new class group with code: {}", request.getCode());
        
        // Check if class group with code already exists
        if (classGroupRepository.findByCode(request.getCode()) != null) {
            throw new IllegalArgumentException("Class group with code " + request.getCode() + " already exists");
        }

        ClassGroup classGroup = classGroupMapper.toEntity(request);
        classGroup = classGroupRepository.save(classGroup);
        
        return classGroupMapper.toResponse(classGroup);
    }

    @Override
    public ClassGroupResponse update(String id, ClassGroupRequest request) {
        log.info("Updating class group with id: {}", id);
        
        ClassGroup classGroup = classGroupRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Class group not found with id: " + id));

        // Check if new code is already taken by another class group
        ClassGroup existingWithCode = classGroupRepository.findByCode(request.getCode());
        if (existingWithCode != null && !existingWithCode.getId().equals(id)) {
            throw new IllegalArgumentException("Class group with code " + request.getCode() + " already exists");
        }

        classGroupMapper.updateEntity(classGroup, request);
        classGroup = classGroupRepository.save(classGroup);
        
        return classGroupMapper.toResponse(classGroup);
    }

    @Override
    public void delete(String id) {
        log.info("Deleting class group with id: {}", id);
        
        if (!classGroupRepository.existsById(id)) {
            throw new ResourceNotFoundException("Class group not found with id: " + id);
        }
        
        classGroupRepository.deleteById(id);
    }

    @Override
    public ClassGroupResponse findById(String id) {
        log.info("Finding class group with id: {}", id);
        
        ClassGroup classGroup = classGroupRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Class group not found with id: " + id));
        
        return classGroupMapper.toResponse(classGroup);
    }

    @Override
    public ClassGroupResponse findByCode(String code) {
        log.info("Finding class group with code: {}", code);
        
        ClassGroup classGroup = classGroupRepository.findByCode(code);
        if (classGroup == null) {
            throw new ResourceNotFoundException("Class group not found with code: " + code);
        }
        
        return classGroupMapper.toResponse(classGroup);
    }

    @Override
    public Page<ClassGroupResponse> findAll(Pageable pageable) {
        log.info("Finding all class groups with page: {}, size: {}", pageable.getPageNumber(), pageable.getPageSize());
        
        return classGroupRepository.findAll(pageable)
                .map(classGroupMapper::toResponse);
    }

    @Override
    public Page<ClassGroupResponse> findByCohortId(String cohortId, Pageable pageable) {
        log.info("Finding class groups for cohort: {}", cohortId);
        
        return classGroupRepository.findByCohortId(cohortId, pageable)
                .map(classGroupMapper::toResponse);
    }

    @Override
    public Page<ClassGroupResponse> findByMajorId(String majorId, Pageable pageable) {
        log.info("Finding class groups for major: {}", majorId);
        
        return classGroupRepository.findByMajorId(majorId, pageable)
                .map(classGroupMapper::toResponse);
    }

    @Override
    public Page<ClassGroupResponse> findByIsActive(Boolean isActive, Pageable pageable) {
        log.info("Finding class groups with isActive: {}", isActive);
        
        return classGroupRepository.findByIsActive(isActive, pageable)
                .map(classGroupMapper::toResponse);
    }

    @Override
    public Page<ClassGroupResponse> search(String keyword, Pageable pageable) {
        log.info("Searching class groups with keyword: {}", keyword);
        
        return classGroupRepository.search(keyword, pageable)
                .map(classGroupMapper::toResponse);
    }
}
