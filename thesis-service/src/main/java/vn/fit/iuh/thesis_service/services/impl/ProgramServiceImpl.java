package vn.fit.iuh.thesis_service.services.impl;

import lombok.Builder;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import vn.fit.iuh.thesis_service.constants.enums.DegreeLevel;
import vn.fit.iuh.thesis_service.domain.ClassGroup;
import vn.fit.iuh.thesis_service.domain.Cohort;
import vn.fit.iuh.thesis_service.domain.Program;
import vn.fit.iuh.thesis_service.domain.ProgramVersion;
import vn.fit.iuh.thesis_service.dtos.request.ProgramRequest;
import vn.fit.iuh.thesis_service.dtos.response.PaginationResponse;
import vn.fit.iuh.thesis_service.dtos.response.ProgramResponse;
import vn.fit.iuh.thesis_service.dtos.response.ProgramSelectAllResponse;
import vn.fit.iuh.thesis_service.mappers.ProgramMapper;
import vn.fit.iuh.thesis_service.repositories.ClassGroupRepository;
import vn.fit.iuh.thesis_service.repositories.CohortRepository;
import vn.fit.iuh.thesis_service.repositories.ProgramRepository;
import vn.fit.iuh.thesis_service.repositories.ProgramVersionRepository;
import vn.fit.iuh.thesis_service.services.PaginationService;
import vn.fit.iuh.thesis_service.services.ProgramService;

import java.util.ArrayList;
import java.util.List;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file ProgramServiceImpl.java
 * @date 6/8/2025 4:52 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */

@Slf4j
@Service
@RequiredArgsConstructor
public class ProgramServiceImpl implements ProgramService {
    private final ProgramRepository programRepository;
    private final ProgramMapper programMapper;
    private final PaginationService paginationService;
    private final ClassGroupRepository classGroupRepository;
    private final CohortRepository cohortRepository;
    private final ProgramVersionRepository programVersionRepository;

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

    @Override
    public List<ProgramSelectAllResponse> findAllSelectAll() {
        List<Program> programs = programRepository.findAll();
        return programMapper.toSelectAllResponse(programs);
    }

    @Override
    public List<ProgramSelectAllResponse> findAllBySelectAllAndMajorCode(String code) {
        List<ProgramSelectAllResponse> result = new ArrayList<>();

        if (code != null && !code.isEmpty()) {
            List<ClassGroup> classGroupList = classGroupRepository.findAllByMajorId(code);
            if (classGroupList != null && !classGroupList.isEmpty()) {
                for (ClassGroup classGroup : classGroupList) {
                    Cohort cohort = cohortRepository.findById(classGroup.getCohortId())
                            .orElseThrow(() -> new RuntimeException("Cohort not found for class group: " + classGroup.getId()));

                    ProgramVersion programVersion = programVersionRepository.findById(cohort.getProgramVersionId())
                            .orElseThrow(() -> new RuntimeException("Program version not found for cohort: " + cohort.getId()));

                    Program program = programRepository.findById(programVersion.getProgramId())
                            .orElseThrow(() -> new RuntimeException("Program not found for program version: " + programVersion.getId()));

                    ProgramSelectAllResponse dto = programMapper.toSelectAllResponseByMajor(program, cohort.getId());
                    if (dto != null) {
                        result.add(dto);
                    }
                }
            }
        }
        return result;
    }
} 