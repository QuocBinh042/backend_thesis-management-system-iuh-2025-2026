package vn.fit.iuh.thesis_service.services.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import vn.fit.iuh.thesis_service.constants.enums.DegreeLevel;
import vn.fit.iuh.thesis_service.domain.Program;
import vn.fit.iuh.thesis_service.dtos.request.ProgramRequest;
import vn.fit.iuh.thesis_service.dtos.response.PaginationResponse;
import vn.fit.iuh.thesis_service.dtos.response.ProgramResponse;
import vn.fit.iuh.thesis_service.mappers.ProgramMapper;
import vn.fit.iuh.thesis_service.repositories.ProgramRepository;
import vn.fit.iuh.thesis_service.services.PaginationService;
import vn.fit.iuh.thesis_service.services.ProgramService;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file ProgramServiceImpl.java
 * @date 6/8/2025 4:52 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */

@Service
@RequiredArgsConstructor
public class ProgramServiceImpl implements ProgramService {
    private final ProgramRepository programRepository;
    private final ProgramMapper programMapper;
    private final PaginationService paginationService;

    @Override
    public ProgramResponse create(ProgramRequest request) {
        Program entity = programMapper.toEntity(request);
        return programMapper.toResponse(programRepository.save(entity));
    }

    @Override
    public ProgramResponse update(String id, ProgramRequest request) {
        Program entity = programRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Program not found"));
        Program updated = programMapper.toEntity(request);
        updated.setId(id);
        return programMapper.toResponse(programRepository.save(updated));
    }

    @Override
    public void delete(String id) {
        programRepository.deleteById(id);
    }

    @Override
    public ProgramResponse findById(String id) {
        return programRepository.findById(id)
                .map(programMapper::toResponse)
                .orElseThrow(() -> new RuntimeException("Program not found"));
    }

    @Override
    public PaginationResponse<ProgramResponse> findAll(int page, int pageSize) {
        Pageable pageable = paginationService.createPageable(page, pageSize);
        Page<ProgramResponse> programPage = programRepository.findAll(pageable)
                .map(programMapper::toResponse);
        return paginationService.paginate(programPage);
    }

    @Override
    public PaginationResponse<ProgramResponse> findByDegreeLevel(String degreeLevel, int page, int pageSize) {
        DegreeLevel level = DegreeLevel.valueOf(degreeLevel);
        Pageable pageable = paginationService.createPageable(page, pageSize);
        Page<ProgramResponse> programPage = programRepository.findByDegreeLevel(level, pageable)
                .map(programMapper::toResponse);
        return paginationService.paginate(programPage);
    }
} 