package vn.fit.iuh.thesis_service.services.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import vn.fit.iuh.thesis_service.constants.enums.DegreeLevel;
import vn.fit.iuh.thesis_service.domain.*;
import vn.fit.iuh.thesis_service.domain.value.ProgramEntry;
import vn.fit.iuh.thesis_service.dtos.request.ProgramRequest;
import vn.fit.iuh.thesis_service.dtos.request.ProgramSelectOptionsByProgramEntriesAndCohortIdRequest;
import vn.fit.iuh.thesis_service.dtos.response.PaginationResponse;
import vn.fit.iuh.thesis_service.dtos.response.ProgramResponse;
import vn.fit.iuh.thesis_service.dtos.response.ProgramSelectAllResponse;
import vn.fit.iuh.thesis_service.dtos.response.ProgramSelectOptionsByProgramEntriesAndCohortIdResponse;
import vn.fit.iuh.thesis_service.mappers.ProgramMapper;
import vn.fit.iuh.thesis_service.repositories.ClassGroupRepository;
import vn.fit.iuh.thesis_service.repositories.CohortRepository;
import vn.fit.iuh.thesis_service.repositories.ProgramRepository;
import vn.fit.iuh.thesis_service.repositories.ProgramVersionRepository;
import vn.fit.iuh.thesis_service.services.PaginationService;
import vn.fit.iuh.thesis_service.services.ProgramService;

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

            for (ProgramEntry entry : cohort.getProgramEntries()) {
                String programVersionId = entry.getProgramVersionId();
                log.info("ProgramVersion id from cohort entry: {}", programVersionId);

                ProgramVersion programVersion = programVersionRepository.findById(programVersionId)
                        .orElseThrow(() -> new RuntimeException("Program version not found for cohort entry: " + programVersionId));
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
        }

        log.info("Total programs found for major majorId {}: {}", majorId, result.size());
        return result;
    }

    @Override
    public List<ProgramSelectOptionsByProgramEntriesAndCohortIdResponse> findSelectOptionsByProgramEntriesAndCohortId(
            ProgramSelectOptionsByProgramEntriesAndCohortIdRequest request) {

        List<ProgramSelectOptionsByProgramEntriesAndCohortIdResponse> result = new ArrayList<>();
        String cohortId = request.getCohortId();
        List<ProgramEntry> programEntries = request.getProgramEntryId();

        if (cohortId == null || cohortId.isEmpty() || programEntries == null || programEntries.isEmpty()) {
            return result;
        }

        for (ProgramEntry entry : programEntries) {
            ProgramVersion programVersion = programVersionRepository.findById(entry.getProgramVersionId())
                    .orElseThrow(() -> new RuntimeException("Program version not found for id: " + entry.getProgramVersionId()));

            Program program = programRepository.findById(programVersion.getProgramId())
                    .orElseThrow(() -> new RuntimeException("Program not found for id: " + programVersion.getProgramId()));

            ProgramSelectOptionsByProgramEntriesAndCohortIdResponse dto =
                    ProgramSelectOptionsByProgramEntriesAndCohortIdResponse.builder()
                            .id(programVersion.getId())
                            .name(program.getName())
                            .description(program.getDescription())
                            .degreeLevel(program.getDegreeLevel())
                            .track(program.getTrack())
                            .build();

            result.add(dto);
        }

        log.info("Found {} program entries for cohortId: {}", result.size(), cohortId);
        return result;
    }


}