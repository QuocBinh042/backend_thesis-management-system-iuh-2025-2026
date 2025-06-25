package vn.fit.iuh.thesis_service.services.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Service;
import vn.fit.iuh.thesis_service.constants.enums.CohortStatus;
import vn.fit.iuh.thesis_service.constants.enums.DegreeLevel;
import vn.fit.iuh.thesis_service.constants.enums.MasterTrack;
import vn.fit.iuh.thesis_service.constants.enums.MilestoneStatus;
import vn.fit.iuh.thesis_service.domain.Cohort;
import vn.fit.iuh.thesis_service.domain.Program;
import vn.fit.iuh.thesis_service.domain.ProgramVersion;
import vn.fit.iuh.thesis_service.domain.value.ProgramEntry;
import vn.fit.iuh.thesis_service.domain.value.StageTiming;
import vn.fit.iuh.thesis_service.dtos.request.CohortCreateRequest;
import vn.fit.iuh.thesis_service.dtos.request.CohortFindByNameRequest;
import vn.fit.iuh.thesis_service.dtos.request.CohortRequest;
import vn.fit.iuh.thesis_service.dtos.request.UpdateStageTimingRequest;
import vn.fit.iuh.thesis_service.dtos.response.*;
import vn.fit.iuh.thesis_service.exceptions.DuplicateResourceException;
import vn.fit.iuh.thesis_service.exceptions.NotFoundException;
import vn.fit.iuh.thesis_service.exceptions.ResourceNotFoundException;
import vn.fit.iuh.thesis_service.mappers.CohortMapper;
import vn.fit.iuh.thesis_service.repositories.ClassGroupRepository;
import vn.fit.iuh.thesis_service.repositories.CohortRepository;
import vn.fit.iuh.thesis_service.repositories.ProgramRepository;
import vn.fit.iuh.thesis_service.repositories.ProgramVersionRepository;
import vn.fit.iuh.thesis_service.services.CohortService;
import vn.fit.iuh.thesis_service.services.PaginationService;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file CohortServiceImpl.java
 * @date 6/8/2025 4:53 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */

@Slf4j
@Service
@RequiredArgsConstructor
public class CohortServiceImpl implements CohortService {

    private final CohortRepository cohortRepository;
    private final CohortMapper cohortMapper;
    private final PaginationService paginationService;
    private final ProgramVersionRepository programVersionRepository;
    private final ProgramRepository programRepository;
    private final MongoTemplate mongo;
    private final ClassGroupRepository classGroupRepository;

    @Override
    public CohortResponse create(CohortCreateRequest request) {
        List<ProgramVersion> versions =
                programVersionRepository.findProgramVersionByDegreeLevelAndIsActive(request.getDegreeLevel(), true);

        Map<MasterTrack, ProgramVersion> latestByTrack = versions.stream()
                .collect(Collectors.toMap(
                        ProgramVersion::getTrack,
                        Function.identity(),
                        (v1, v2) -> v1.getCreatedAt().isAfter(v2.getCreatedAt()) ? v1 : v2
                ));

        List<String> newVersionIds = latestByTrack.values().stream()
                .map(ProgramVersion::getId)
                .sorted()
                .toList();

        // 2. Kiểm tra trùng lặp trên name + versions
        List<Cohort> existingList = cohortRepository.findCohortByName(request.getName());
        for (Cohort existing : existingList) {
            List<String> existVersionIds = existing.getProgramEntries().stream()
                    .map(ProgramEntry::getProgramVersionId)
                    .sorted()
                    .toList();
            if (existVersionIds.equals(newVersionIds)) {
                throw new DuplicateResourceException(
                        "Cohort",
                        "name and programVersionIds",
                        request.getName() + " | " + newVersionIds
                );
            }
        }

        // 3. Build entity và programEntries
        Cohort cohort = cohortMapper.toEntity(request);
        if (cohort.getStatus() == null) {
            cohort.setStatus(CohortStatus.IN_PROGRESS);
        }
        List<ProgramEntry> entries = latestByTrack.values().stream()
                .map(ver -> {
                    Map<String, StageTiming> timings = new LinkedHashMap<>();
                    ver.getStageMeta().forEach((stageKey, meta) -> {
                        timings.put(stageKey, StageTiming.builder()
                                .label(meta.getLabel())
                                .startDate(null)
                                .endDate(null)
                                .status(MilestoneStatus.NOT_STARTED)
                                .note(null)
                                .build());
                    });
                    return ProgramEntry.builder()
                            .programVersionId(ver.getId())
                            .stageTimings(timings)
                            .build();
                })
                .toList();
        cohort.setProgramEntries(entries);

        // 4. Lưu và trả về
        Cohort saved = cohortRepository.save(cohort);
        CohortResponse response = cohortMapper.toResponse(saved);
        log.info("Created cohort id={}, name={}", response.getId(), response.getName());
        return response;
    }

    @Override
    public CohortResponse updateStageTiming(String cohortId, String programVersionId, String stageKey, UpdateStageTimingRequest timingRequest) {
        log.info("Updating stage timing for cohortId={}, programVersionId={}, stageKey={}", cohortId, programVersionId, stageKey);
        Cohort cohort = cohortRepository.findById(cohortId)
                .orElseThrow(() -> {
                    log.warn("Cohort not found with id: {}", cohortId);
                    return new ResourceNotFoundException("Cohort", "id", cohortId);
                });

        ProgramEntry entry = cohort.getProgramEntries().stream()
                .filter(e -> e.getProgramVersionId().equals(programVersionId))
                .findFirst().orElseThrow(() -> {
                    log.warn("Program entry not found for programVersionId: {} in cohortId: {}", programVersionId, cohortId);
                    return new ResourceNotFoundException("ProgramEntry", "programVersionId", programVersionId);
                });

        StageTiming timing = entry.getStageTimings().get(stageKey);
        if (timing == null) {
            log.warn("Stage key not found: {} in programVersionId: {} for cohortId: {}", stageKey, programVersionId, cohortId);
            throw new ResourceNotFoundException("StageTiming", "stageKey", stageKey);
        }
        timing.setStartDate(timingRequest.getStartDate());
        timing.setEndDate(timingRequest.getEndDate());
        cohortRepository.save(cohort);
        log.info("Updated stage timing for cohortId={}, programVersionId={}, stageKey={}", cohortId, programVersionId, stageKey);
        return cohortMapper.toResponse(cohort);
    }


    @Override
    public CohortResponse update(String id, CohortRequest request) {
        Cohort entity = cohortRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Cohort not found"));
        Cohort updated = cohortMapper.toEntity(request);
        updated.setId(id);
        Cohort saved = cohortRepository.save(updated);
        CohortResponse response = cohortMapper.toResponse(saved);
        log.info("Updated cohort with id: {}, name: {}", response.getId(), response.getName());
        return response;
    }

    @Override
    public void delete(String id) {
        cohortRepository.deleteById(id);
        log.info("Deleted cohort with id: {}", id);
    }

    @Override
    public CohortResponse findById(String id) {
        Cohort cohort = cohortRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Cohort not found"));
        CohortResponse response = cohortMapper.toResponse(cohort);
        log.info("Found cohort with id: {}, name: {}", response.getId(), response.getName());
        return response;
    }

    @Override
    public PaginationResponse<CohortResponse> findAll(int page, int pageSize) {
        Pageable pageable = paginationService.createPageable(page, pageSize);
        Page<CohortResponse> cohortPage = cohortRepository.findAll(pageable)
                .map(cohortMapper::toResponse);
        log.info("Fetched {} cohorts (page {}, size {})", cohortPage.getTotalElements(), page, pageSize);
        return paginationService.paginate(cohortPage);
    }

    @Override
    public PaginationResponse<CohortResponse> findByIntakeYear(Integer intakeYear, int page, int pageSize) {
        Pageable pageable = paginationService.createPageable(page, pageSize);
        Page<CohortResponse> cohortPage = cohortRepository.findByIntakeYear(intakeYear, pageable)
                .map(cohortMapper::toResponse);
        log.info("Found {} cohorts with intakeYear: {}", cohortPage.getTotalElements(), intakeYear);
        return paginationService.paginate(cohortPage);
    }

    @Override
    public CohortFindByNameResponse findByName(CohortFindByNameRequest request) {
        Optional<Cohort> cohortOptional = cohortRepository.findByName(request.getName());
        if (cohortOptional.isPresent()) {
            Cohort cohort = cohortOptional.get();
            CohortFindByNameResponse response = cohortMapper.toResponseFindByName(cohort);
            log.info("Found cohort with name: {}, id: {}", response.getName(), response.getId());
            return response;
        } else {
            throw new RuntimeException("Cohort not found with name: " + request.getName());
        }
    }


    @Override
    public ProgramFindByCohortResponse findByProgramByCohortId(String cohortId) {
        Cohort cohort = cohortRepository.findById(cohortId)
                .orElseThrow(() -> new RuntimeException("Cohort not found with id: " + cohortId));

        ProgramEntry entry = cohort.getProgramEntries().stream()
                .findFirst()
                .orElseThrow(() -> new RuntimeException("No program entry for cohort id: " + cohortId));
        String programVersionId = entry.getProgramVersionId();

        ProgramVersion programVersion = programVersionRepository.findById(programVersionId)
                .orElseThrow(() -> new RuntimeException("ProgramVersion not found with id: " + programVersionId));

        if (!programVersion.isActive()) {
            throw new RuntimeException("Program version is not active: " + programVersionId);
        }

        Program program = programRepository.findById(programVersion.getProgramId())
                .orElseThrow(() -> new RuntimeException("Program not found with id: " + programVersion.getProgramId()));
        log.info("Program found with id: {}", program.getId());

        ProgramFindByCohortResponse response = ProgramFindByCohortResponse.builder()
                .id(program.getId())
                .name(program.getName())
                .degreeLevel(program.getDegreeLevel())
                .track(program.getTrack())
                .intakeYear(cohort.getIntakeYear())
                .graduationYear(cohort.getGraduationYear())
                .build();
        log.info("ProgramFindByCohortResponse ready for cohortId: {}", cohortId);

        return response;
    }

    @Override
    public PaginationResponse<CohortResponse> search(
            Integer intakeFrom,
            Integer intakeTo,
            DegreeLevel degreeLevel,
            CohortStatus status,
            int page,
            int pageSize
    ) {
        List<Criteria> crits = new ArrayList<>();

        if (intakeFrom != null) {
            crits.add(Criteria.where("intake_year").gte(intakeFrom));
        }
        if (intakeTo != null) {
            crits.add(Criteria.where("intake_year").lte(intakeTo));
        }

        if (degreeLevel != null) {
            List<ProgramVersion> programVersionByDegreeLevel =
                    programVersionRepository.findProgramVersionByDegreeLevel(degreeLevel);
            log.info("Found versions for {}: {}", degreeLevel, programVersionByDegreeLevel);

            List<String> versionIds = programVersionByDegreeLevel.stream()
                    .map(ProgramVersion::getId)
                    .toList();

            if (!versionIds.isEmpty()) {
                crits.add(
                        Criteria.where("program_entries.program_version_id")
                                .in(versionIds)
                );
            }
        }

        if (status != null) {
            crits.add(Criteria.where("status").is(status));
        }

        Query q = new Query();
        if (!crits.isEmpty()) {
            q.addCriteria(new Criteria().andOperator(crits.toArray(new Criteria[0])));
        }

        long total = mongo.count(q, Cohort.class);

        Pageable pageable = paginationService.createPageable(page, pageSize);
        q.with(pageable);

        List<Cohort> list = mongo.find(q, Cohort.class);
        Page<Cohort> pageCohorts = new PageImpl<>(list, pageable, total);

        PaginationResponse<CohortResponse> resp = paginationService.paginate(
                pageCohorts.map(cohortMapper::toResponse)
        );

        log.info("Search cohorts result: total={}, page={}, size={}", total, page, pageSize);
        return resp;
    }

    @Override
    public List<CohortSelectAllOptionResponse> selectAllOptions() {
        List<Cohort> cohorts = cohortRepository.findAllByStatusNot(CohortStatus.CLOSED);
        if (cohorts.isEmpty()) {
            log.warn("No cohorts found for select options");
            throw new NotFoundException("Không tìm thấy nhóm nào để chọn");
        }

        return cohortMapper.toSelectAllOptionResponse(cohorts);
    }


} 
