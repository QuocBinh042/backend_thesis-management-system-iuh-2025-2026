package vn.fit.iuh.thesis_service.services.academic;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import vn.fit.iuh.thesis_service.constants.enums.DegreeLevel;

import vn.fit.iuh.thesis_service.domain.academic.ClassGroup;
import vn.fit.iuh.thesis_service.domain.academic.Cohort;
import vn.fit.iuh.thesis_service.domain.academic.Program;
import vn.fit.iuh.thesis_service.domain.academic.ProgramVersion;
import vn.fit.iuh.thesis_service.dtos.request.academic.ProgramRequest;
import vn.fit.iuh.thesis_service.dtos.request.academic.ProgramSelectByCohortRequest;
import vn.fit.iuh.thesis_service.dtos.response.academic.PaginationResponse;
import vn.fit.iuh.thesis_service.dtos.response.academic.ProgramResponse;
import vn.fit.iuh.thesis_service.dtos.response.academic.ProgramSelectAllResponse;
import vn.fit.iuh.thesis_service.dtos.response.academic.ProgramSelectByCohortResponse;
import vn.fit.iuh.thesis_service.mappers.academic.ProgramMapper;
import vn.fit.iuh.thesis_service.repositories.academic.ClassGroupRepository;
import vn.fit.iuh.thesis_service.repositories.academic.CohortRepository;
import vn.fit.iuh.thesis_service.repositories.academic.ProgramRepository;
import vn.fit.iuh.thesis_service.repositories.academic.ProgramVersionRepository;
import vn.fit.iuh.thesis_service.services.PaginationService;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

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
    public List<ProgramSelectAllResponse> findAllBySelectAllAndMajorId(String majorId) {
        log.info("Finding programs for major majorId: {}", majorId);
        Set<String> uniqueKeySet = new HashSet<>(); // để tránh duplicate
        List<ProgramSelectAllResponse> result = new ArrayList<>();

        if (majorId == null || majorId.isEmpty()) {
            log.warn("Major majorId is null or empty");
            return result;
        }

        List<ClassGroup> classGroups = classGroupRepository.findAllByMajorId(majorId);
        log.info("Found {} class groups for major id {}", classGroups.size(), majorId);

        for (ClassGroup classGroup : classGroups) {
            String cohortId = classGroup.getCohortId();
            Cohort cohort = cohortRepository.findById(cohortId)
                    .orElseThrow(() -> new RuntimeException("Cohort not found for class group: " + classGroup.getId()));
            log.info("Cohort found for class group {}: {}", classGroup.getId(), cohortId);

            if (cohort.getProgramVersionInfo() == null || cohort.getProgramVersionInfo().isEmpty()) {
                throw new RuntimeException("No program version info found for cohort: " + cohortId);
            }
            String programVersionId = cohort.getProgramVersionInfo().get(0).getProgramVersionId();
            log.info("ProgramVersion id from cohort: {}", programVersionId);

            ProgramVersion programVersion = programVersionRepository.findById(programVersionId)
                    .orElseThrow(() -> new RuntimeException("Program version not found for cohort: " + programVersionId));
            log.info("ProgramVersion found with id: {}", programVersionId);

            Program program = programRepository.findById(programVersion.getProgramId())
                    .orElseThrow(() -> new RuntimeException("Program not found for program version: " + programVersion.getId()));
            log.info("Program found with id: {}", program.getId());

            String key = program.getId() + "-" + cohort.getId();
            if (uniqueKeySet.add(key)) {
                ProgramSelectAllResponse dto = programMapper.toSelectAllResponseByMajor(program, cohort.getId());
                log.info("Mapped ProgramSelectAllResponse for program {} and cohort {}", program.getId(), cohort.getId());

                if (dto != null) {
                    result.add(dto);
                }
            }
        }

        log.info("Total programs found for major majorId {}: {}", majorId, result.size());
        return result;
    }

    @Override
    public List<ProgramSelectByCohortResponse> findProgramByCohortId(ProgramSelectByCohortRequest request) {
        List<ProgramSelectByCohortResponse> result = new ArrayList<>();
        String cohortId = request.getCohortId();

        if (cohortId == null || cohortId.isEmpty()) {
            return result;
        }

        Cohort cohort = cohortRepository.findById(cohortId)
                .orElseThrow(() -> new RuntimeException("Cohort not found for id: " + cohortId));

        // Get the first program version info
        if (cohort.getProgramVersionInfo() == null || cohort.getProgramVersionInfo().isEmpty()) {
            throw new RuntimeException("No program version info found for cohort: " + cohortId);
        }
        
        String programVersionId = cohort.getProgramVersionInfo().get(0).getProgramVersionId();
        ProgramVersion programVersion = programVersionRepository.findById(programVersionId)
                .orElseThrow(() -> new RuntimeException("Program version not found for id: " + programVersionId));

        Program program = programRepository.findById(programVersion.getProgramId())
                .orElseThrow(() -> new RuntimeException("Program not found for id: " + programVersion.getProgramId()));

        ProgramSelectByCohortResponse dto =
                ProgramSelectByCohortResponse.builder()
                        .id(programVersion.getId())
                        .name(program.getName())
                        .description(program.getDescription())
                        .degreeLevel(program.getDegreeLevel())
                        .track(program.getTrack())
                        .build();

        result.add(dto);

        log.info("Found program for cohortId: {}", cohortId);
        return result;
    }
}