package vn.fit.iuh.thesis_service.services.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import vn.fit.iuh.thesis_service.domain.Major;
import vn.fit.iuh.thesis_service.dtos.request.MajorFindByFacultyIdRequest;
import vn.fit.iuh.thesis_service.dtos.request.MajorRequest;
import vn.fit.iuh.thesis_service.dtos.response.MajorFindByFacultyIdResponse;
import vn.fit.iuh.thesis_service.dtos.response.MajorResponse;
import vn.fit.iuh.thesis_service.dtos.response.PaginationResponse;
import vn.fit.iuh.thesis_service.exceptions.ResourceNotFoundException;
import vn.fit.iuh.thesis_service.mappers.MajorMapper;
import vn.fit.iuh.thesis_service.repositories.MajorRepository;
import vn.fit.iuh.thesis_service.services.MajorService;
import vn.fit.iuh.thesis_service.services.PaginationService;

import java.util.List;
import java.util.stream.Collectors;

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
    private final PaginationService paginationService;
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
    public PaginationResponse<MajorResponse> findAll(int page, int pageSize) {
        log.info("Finding all majors with page: {}, size: {}", page, pageSize);
        Pageable pageable = paginationService.createPageable(page, pageSize);
        Page<Major> majors = majorRepository.findAll(pageable);
        return paginationService.paginate(majors.map(majorMapper::toResponse));
    }

    @Override
    public PaginationResponse<MajorResponse> findByFacultyId(String facultyId, int page, int pageSize) {
        log.info("Finding majors for faculty: {} with page: {}, size: {}", facultyId, page, pageSize);
        Pageable pageable = paginationService.createPageable(page, pageSize);
        Page<Major> majors = majorRepository.findByFacultyId(facultyId, pageable);
        return paginationService.paginate(majors.map(majorMapper::toResponse));
    }

    @Override
    public PaginationResponse<MajorResponse> findByIsActive(Boolean isActive, int page, int pageSize) {
        log.info("Finding majors with isActive: {} with page: {}, size: {}", isActive, page, pageSize);
        Pageable pageable = paginationService.createPageable(page, pageSize);
        Page<Major> majors = majorRepository.findByIsActive(isActive, pageable);
        return paginationService.paginate(majors.map(majorMapper::toResponse));
    }

    @Override
    public PaginationResponse<MajorResponse> search(String keyword, int page, int pageSize) {
        log.info("Searching majors with keyword: {} with page: {}, size: {}", keyword, page, pageSize);
        Pageable pageable = paginationService.createPageable(page, pageSize);
        Page<Major> majors = majorRepository.search(keyword, pageable);
        return paginationService.paginate(majors.map(majorMapper::toResponse));
    }

    @Override
    public List<MajorFindByFacultyIdResponse> findByFacultyId(String majorFindByFacultyIdRequest) {
    List<Major> majors = majorRepository.findByFacultyIdAndActive(majorFindByFacultyIdRequest, true);
    if (majors.isEmpty()) {
        throw new ResourceNotFoundException("Major", "facultyId", majorFindByFacultyIdRequest);
    }
   majors.forEach(major -> System.out.println(major.getName()));
    return majors.stream()
            .map(majorMapper::toFindByFacultyIdResponse)
            .collect(Collectors.toList());
    }

    @Override
    public List<MajorFindByFacultyIdResponse> findAllByFacultyId(String majorFindByFacultyIdRequest) {
        List<Major> majors = majorRepository.findAllByFacultyId(majorFindByFacultyIdRequest);
        if (majors.isEmpty()) {
            throw new ResourceNotFoundException("Major", "facultyId", majorFindByFacultyIdRequest);
        }
        majors.forEach(major -> System.out.println(major.getName()));
        return majors.stream()
                .map(majorMapper::toFindByFacultyIdResponse)
                .collect(Collectors.toList());
    }
}
