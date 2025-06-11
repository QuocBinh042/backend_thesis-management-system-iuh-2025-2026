package vn.fit.iuh.thesis_service.services.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import vn.fit.iuh.thesis_service.domain.Major;
import vn.fit.iuh.thesis_service.dtos.request.MajorRequest;
import vn.fit.iuh.thesis_service.dtos.response.MajorResponse;
import vn.fit.iuh.thesis_service.exceptions.ResourceNotFoundException;
import vn.fit.iuh.thesis_service.mappers.MajorMapper;
import vn.fit.iuh.thesis_service.repositories.MajorRepository;
import vn.fit.iuh.thesis_service.services.MajorService;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file MajorServiceImpl.java
 * @date 6/11/2025 3:07 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MajorServiceImpl implements MajorService {
    private final MajorRepository majorRepository;
    private final MajorMapper majorMapper;

    @Override
    public MajorResponse create(MajorRequest request) {
        log.info("Creating new major with code: {}", request.getCode());
        
        // Check if major with code already exists
        if (majorRepository.findByCode(request.getCode()) != null) {
            throw new IllegalArgumentException("Major with code " + request.getCode() + " already exists");
        }

        Major major = majorMapper.toEntity(request);
        major = majorRepository.save(major);
        
        return majorMapper.toResponse(major);
    }

    @Override
    public MajorResponse update(String id, MajorRequest request) {
        log.info("Updating major with id: {}", id);
        
        Major major = majorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Major", "id", id));

        // Check if new code is already taken by another major
        Major existingWithCode = majorRepository.findByCode(request.getCode());
        if (existingWithCode != null && !existingWithCode.getId().equals(id)) {
            throw new IllegalArgumentException("Major with code " + request.getCode() + " already exists");
        }

        majorMapper.updateEntity(major, request);
        major = majorRepository.save(major);
        
        return majorMapper.toResponse(major);
    }

    @Override
    public void delete(String id) {
        log.info("Deleting major with id: {}", id);
        
        if (!majorRepository.existsById(id)) {
            throw new ResourceNotFoundException("Major", "id", id);
        }
        
        majorRepository.deleteById(id);
    }

    @Override
    public MajorResponse findById(String id) {
        log.info("Finding major with id: {}", id);
        
        Major major = majorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Major", "id", id));
        
        return majorMapper.toResponse(major);
    }

    @Override
    public MajorResponse findByCode(String code) {
        log.info("Finding major with code: {}", code);
        
        Major major = majorRepository.findByCode(code);
        if (major == null) {
            throw new ResourceNotFoundException("Major", "code", code);
        }
        
        return majorMapper.toResponse(major);
    }

    @Override
    public Page<MajorResponse> findAll(Pageable pageable) {
        log.info("Finding all majors with page: {}, size: {}", pageable.getPageNumber(), pageable.getPageSize());
        
        return majorRepository.findAll(pageable)
                .map(majorMapper::toResponse);
    }

    @Override
    public Page<MajorResponse> findByDepartmentId(String departmentId, Pageable pageable) {
        log.info("Finding majors for department: {}", departmentId);
        
        return majorRepository.findByDepartmentId(departmentId, pageable)
                .map(majorMapper::toResponse);
    }

    @Override
    public Page<MajorResponse> findByIsActive(Boolean isActive, Pageable pageable) {
        log.info("Finding majors with isActive: {}", isActive);
        
        return majorRepository.findByIsActive(isActive, pageable)
                .map(majorMapper::toResponse);
    }

    @Override
    public Page<MajorResponse> search(String keyword, Pageable pageable) {
        log.info("Searching majors with keyword: {}", keyword);
        
        return majorRepository.search(keyword, pageable)
                .map(majorMapper::toResponse);
    }
}
