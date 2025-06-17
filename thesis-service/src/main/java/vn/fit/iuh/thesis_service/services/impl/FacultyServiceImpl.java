package vn.fit.iuh.thesis_service.services.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import vn.fit.iuh.thesis_service.domain.Faculty;
import vn.fit.iuh.thesis_service.dtos.request.FacultyFindByNameRequest;
import vn.fit.iuh.thesis_service.dtos.request.FacultyRequest;
import vn.fit.iuh.thesis_service.dtos.response.FacultyFindByNameResponse;
import vn.fit.iuh.thesis_service.dtos.response.FacultyResponse;
import vn.fit.iuh.thesis_service.dtos.response.PaginationResponse;
import vn.fit.iuh.thesis_service.mappers.FacultyMapper;
import vn.fit.iuh.thesis_service.repositories.FacultyRepository;
import vn.fit.iuh.thesis_service.services.FacultyService;
import vn.fit.iuh.thesis_service.services.PaginationService;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file FacultyServiceImpl.java
 * @date 6/12/2025 3:11 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */

@Slf4j
@Service
@RequiredArgsConstructor
public class FacultyServiceImpl implements FacultyService {
    private final FacultyRepository facultyRepository;
    private final FacultyMapper facultyMapper;
    private final PaginationService paginationService;

    @Override
    public FacultyResponse create(FacultyRequest request) {
        Faculty entity = facultyMapper.toEntity(request);
        return facultyMapper.toResponse(facultyRepository.save(entity));
    }

    @Override
    public FacultyResponse update(String id, FacultyRequest request) {
        Faculty entity = facultyRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Faculty not found"));
        facultyMapper.updateEntity(entity, request);
        return facultyMapper.toResponse(facultyRepository.save(entity));
    }

    @Override
    public void delete(String id) {
        facultyRepository.deleteById(id);
    }

    @Override
    public FacultyResponse findById(String id) {
        return facultyRepository.findById(id)
                .map(facultyMapper::toResponse)
                .orElseThrow(() -> new RuntimeException("Faculty not found"));
    }

    @Override
    public PaginationResponse<FacultyResponse> findAll(int page, int pageSize) {
        Page<Faculty> facultyPage = facultyRepository.findAll(PageRequest.of(page, pageSize));
        return paginationService.paginate(facultyPage.map(facultyMapper::toResponse));
    }

    @Override
    public FacultyFindByNameResponse findByName(FacultyFindByNameRequest facultyFindByNameRequest) {
        log.info("Faculty found: {}", facultyFindByNameRequest.getName());
        return facultyRepository.findByNameIgnoreCase(facultyFindByNameRequest.getName())
                .map(facultyMapper::toResponseFindByName)
                .orElseThrow(() -> new RuntimeException("Faculty not found"));
    }
}