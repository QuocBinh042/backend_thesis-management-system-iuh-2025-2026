package vn.fit.iuh.thesis_service.services.academic;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.fit.iuh.thesis_service.constants.enums.CohortStatus;
import vn.fit.iuh.thesis_service.constants.enums.DegreeLevel;
import vn.fit.iuh.thesis_service.constants.enums.MasterTrack;
import vn.fit.iuh.thesis_service.domain.academic.Cohort;
import vn.fit.iuh.thesis_service.domain.academic.Program;
import vn.fit.iuh.thesis_service.domain.academic.ProgramVersion;
import vn.fit.iuh.thesis_service.domain.academic.ProgramVersionInfo;
import vn.fit.iuh.thesis_service.domain.academic.StageTiming;
import vn.fit.iuh.thesis_service.dtos.request.academic.CohortCreateRequest;
import vn.fit.iuh.thesis_service.dtos.request.academic.CohortFindByNameRequest;
import vn.fit.iuh.thesis_service.dtos.request.academic.CohortRequest;
import vn.fit.iuh.thesis_service.dtos.request.academic.UpdateStageTimingRequest;
import vn.fit.iuh.thesis_service.dtos.response.academic.CohortCreateResponse;
import vn.fit.iuh.thesis_service.dtos.response.academic.CohortFindByNameResponse;
import vn.fit.iuh.thesis_service.dtos.response.academic.CohortResponse;
import vn.fit.iuh.thesis_service.dtos.response.academic.CohortSelectAllOptionResponse;
import vn.fit.iuh.thesis_service.dtos.response.academic.CohortStageTimingsResponse;
import vn.fit.iuh.thesis_service.dtos.response.common.PaginationResponse;
import vn.fit.iuh.thesis_service.dtos.response.academic.ProgramFindByCohortResponse;
import vn.fit.iuh.thesis_service.dtos.response.academic.CohortFindByDegreeLevelResponse;
import vn.fit.iuh.thesis_service.dtos.response.academic.ProgramVersionInfoResponse;
import vn.fit.iuh.thesis_service.dtos.response.academic.StageTimingResponse;
import vn.fit.iuh.thesis_service.dtos.response.common.DeleteResponse;
import vn.fit.iuh.thesis_service.exceptions.DuplicateResourceException;
import vn.fit.iuh.thesis_service.exceptions.NotFoundException;
import vn.fit.iuh.thesis_service.exceptions.ResourceNotFoundException;
import vn.fit.iuh.thesis_service.mappers.academic.CohortMapper;
import vn.fit.iuh.thesis_service.repositories.academic.CohortRepository;
import vn.fit.iuh.thesis_service.repositories.academic.ProgramRepository;
import vn.fit.iuh.thesis_service.repositories.academic.ProgramVersionRepository;
import vn.fit.iuh.thesis_service.services.PaginationService;
import vn.iuh.grpc.CheckUsersExistByCohortIdRequest;
import vn.iuh.grpc.CheckUsersExistByCohortIdResponse;
import vn.iuh.grpc.StudentServiceGrpc;
import net.devh.boot.grpc.client.inject.GrpcClient;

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
    
    @GrpcClient("identity-service")
    private StudentServiceGrpc.StudentServiceBlockingStub userGrpcClient;

    @Override
    @Transactional
    public CohortCreateResponse create(CohortCreateRequest request) {
        log.info("[CREATE-COHORT] Creating cohort, name={}, degree={}, intake={}, graduation={}, batch={}",
                request.getName(), request.getDegreeLevel(), request.getIntakeYear(), request.getGraduationYear(), request.getBatch());

        try {
            List<ProgramVersionInfo> programVersionInfoList = new ArrayList<>();

            if (request.getDegreeLevel() == DegreeLevel.MASTER) {
                programVersionInfoList.addAll(createMasterProgramVersionInfos());
            } else {
                programVersionInfoList.add(createDoctoralProgramVersionInfo(request.getDegreeLevel()));
            }

            List<Cohort> existingList = cohortRepository.findCohortByName(request.getName());
            if (!existingList.isEmpty()) {
            log.warn("[CREATE-COHORT] Duplicate cohort, name={}", request.getName());
            throw new DuplicateResourceException("Cohort", "name", request.getName());
            }

            Cohort cohort = cohortMapper.toEntity(request);
            if (cohort.getStatus() == null) {
                cohort.setStatus(CohortStatus.IN_PROGRESS);
            }

            cohort.setProgramVersionInfo(programVersionInfoList);

            Cohort saved = cohortRepository.save(cohort);
            CohortCreateResponse response = cohortMapper.toCohortCreateResponse(saved);

            log.info("[CREATE-COHORT] Created cohort, id={}, name={}, degree={}, versions={}", 
                    response.getId(), response.getName(), request.getDegreeLevel(), programVersionInfoList.size());
            return response;

        } catch (DuplicateResourceException | ResourceNotFoundException e) {
            throw e;
        } catch (Exception e) {
            log.error("[CREATE-COHORT] Failed to create cohort, name={}, error={}", request.getName(), e.getMessage());
            throw new RuntimeException("Không thể tạo khóa học", e);
        }
    }

    @Override
    @Transactional
    public CohortStageTimingsResponse updateStageTiming(String cohortId, String stageKey, UpdateStageTimingRequest timingRequest) {
        log.info("[UPDATE-STAGE-TIMING] Updating timing, cohortId={}, stage={}", cohortId, stageKey);

        try {
            Cohort cohort = cohortRepository.findById(cohortId)
                    .orElseThrow(() -> {
                        log.error("[UPDATE-STAGE-TIMING] Cohort not found, cohortId={}", cohortId);
                        return new ResourceNotFoundException("Cohort", "id", cohortId);
                    });

            StageTiming timing = null;
            for (ProgramVersionInfo programVersionInfo : cohort.getProgramVersionInfo()) {
                timing = programVersionInfo.getStageTimings().get(stageKey);
                if (timing != null) {
                    break;
                }
            }
            
            if (timing == null) {
            log.error("[UPDATE-STAGE-TIMING] Stage not found, stage={}, cohortId={}", stageKey, cohortId);
            throw new ResourceNotFoundException("StageTiming", "stageKey", stageKey);
            }

            log.debug("[UPDATE-STAGE-TIMING] Setting dates, start={}, end={}",
                    timingRequest.getStartDate(), timingRequest.getEndDate());

            timing.setStartDate(timingRequest.getStartDate());
            timing.setEndDate(timingRequest.getEndDate());
            cohortRepository.save(cohort);

            log.info("[UPDATE-STAGE-TIMING] Updated timing, cohortId={}, stage={}", cohortId, stageKey);
            
            CohortStageTimingsResponse response = new CohortStageTimingsResponse();
            response.setCohortId(cohort.getId());
            response.setCohortName(cohort.getName());
            
            if (cohort.getProgramVersionInfo() != null) {
                List<ProgramVersionInfoResponse> programVersionInfoResponses = new ArrayList<>();

                for (ProgramVersionInfo programVersionInfo : cohort.getProgramVersionInfo()) {
                    ProgramVersionInfoResponse programVersionInfoResponse = new ProgramVersionInfoResponse();
                    programVersionInfoResponse.setProgramVersionId(programVersionInfo.getProgramVersionId());

                    LinkedHashMap<String, StageTimingResponse> stageTimingResponses = new LinkedHashMap<>();
                    for (Map.Entry<String, StageTiming> entry : programVersionInfo.getStageTimings().entrySet()) {
                        StageTiming stageTiming = entry.getValue();
                        StageTimingResponse stageTimingResponse = new StageTimingResponse();
                        stageTimingResponse.setLabel(stageTiming.getLabel());
                        stageTimingResponse.setStartDate(stageTiming.getStartDate());
                        stageTimingResponse.setEndDate(stageTiming.getEndDate());
                        stageTimingResponse.setNote(stageTiming.getNote());

                        stageTimingResponses.put(entry.getKey(), stageTimingResponse);
                    }
                    programVersionInfoResponse.setStageTimings(stageTimingResponses);
                    programVersionInfoResponses.add(programVersionInfoResponse);
                }

                response.setProgramVersionInfo(programVersionInfoResponses);
            }

            return response;

        } catch (ResourceNotFoundException e) {
            throw e;
        } catch (Exception e) {
            log.error("[UPDATE-STAGE-TIMING] Failed to update timing, cohortId={}, stage={}, error={}",
                    cohortId, stageKey, e.getMessage());
            throw new RuntimeException("Không thể cập nhật thời gian giai đoạn", e);
        }
    }

    @Override
    @Transactional
    public CohortResponse update(String id, CohortRequest request) {
        log.info("[UPDATE-COHORT] Updating cohort, id={}", id);

        try {
            cohortRepository.findById(id)
                    .orElseThrow(() -> {
                        log.error("[UPDATE-COHORT] Cohort not found, id={}", id);
                        return new ResourceNotFoundException("Cohort", "id", id);
                    });

            log.debug("[UPDATE-COHORT] Found cohort, mapping request");

            Cohort updated = cohortMapper.toEntity(request);
            updated.setId(id);
            Cohort saved = cohortRepository.save(updated);
            CohortResponse response = cohortMapper.toResponse(saved);

            log.info("[UPDATE-COHORT] Updated cohort, id={}, name={}", response.getId(), response.getName());
            return response;

        } catch (ResourceNotFoundException e) {
            throw e;
        } catch (Exception e) {
            log.error("[UPDATE-COHORT] Failed to update cohort, id={}, error={}", id, e.getMessage());
            throw new RuntimeException("Không thể cập nhật khóa học", e);
        }
    }

    @Override
    @Transactional
    public DeleteResponse delete(String id) {
        log.info("[DELETE-COHORT] Deleting cohort, id={}", id);

        try {
            if (!cohortRepository.existsById(id)) {
                log.error("[DELETE-COHORT] Cohort not found, id={}", id);
                return DeleteResponse.builder()
                        .success(false)
                        .canDelete(false)
                        .message("Không tìm thấy khóa học")
                        .reason("Cohort not found")
                        .build();
            }

            try {
                CheckUsersExistByCohortIdRequest request = CheckUsersExistByCohortIdRequest.newBuilder()
                        .setCohortId(id)
                        .build();
                CheckUsersExistByCohortIdResponse response = userGrpcClient.checkUsersExistByCohortId(request);
                
                if (response.getExists()) {
                    log.warn("[DELETE-COHORT] Cannot delete cohort, users exist, id={}", id);
                    return DeleteResponse.builder()
                            .success(false)
                            .canDelete(false)
                            .message("Không thể xóa khóa học")
                            .reason("Vẫn còn người dùng đang sử dụng khóa học này")
                            .build();
                }
            } catch (Exception e) {
                log.error("[DELETE-COHORT] Error checking users, id={}, error={}", id, e.getMessage());
                return DeleteResponse.builder()
                        .success(false)
                        .canDelete(false)
                        .message("Không thể kiểm tra người dùng")
                        .reason("Lỗi khi kiểm tra người dùng đang sử dụng khóa học")
                        .build();
            }

            cohortRepository.deleteById(id);
            log.info("[DELETE-COHORT] Deleted cohort, id={}", id);
            
            return DeleteResponse.builder()
                    .success(true)
                    .canDelete(true)
                    .message("Xóa khóa học thành công")
                    .reason("")
                    .build();

        } catch (Exception e) {
            log.error("[DELETE-COHORT] Failed to delete cohort, id={}, error={}", id, e.getMessage());
            return DeleteResponse.builder()
                    .success(false)
                    .canDelete(false)
                    .message("Không thể xóa khóa học")
                    .reason("Có lỗi xảy ra khi xóa khóa học")
                    .build();
        }
    }

    @Override
    @Transactional(readOnly = true)
    public CohortResponse findById(String id) {
        log.info("[FIND-COHORT-BY-ID] Finding cohort, id={}", id);

        try {
            CohortResponse response = cohortRepository.findById(id)
                    .map(cohortMapper::toResponse)
                    .orElseThrow(() -> {
                        log.error("[FIND-COHORT-BY-ID] Cohort not found, id={}", id);
                        return new ResourceNotFoundException("Cohort", "id", id);
                    });

            log.info("[FIND-COHORT-BY-ID] Found cohort, id={}, name={}", response.getId(), response.getName());
            return response;

        } catch (ResourceNotFoundException e) {
            throw e;
        } catch (Exception e) {
            log.error("[FIND-COHORT-BY-ID] Failed to find cohort, id={}, error={}", id, e.getMessage());
            throw new RuntimeException("Không thể tìm khóa học", e);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public PaginationResponse<CohortResponse> findAll(int page, int pageSize) {
        log.info("[FIND-ALL-COHORTS] Finding cohorts, page={}, size={}", page, pageSize);

        try {
            Pageable pageable = paginationService.createPageable(page, pageSize);
            Page<CohortResponse> cohortPage = cohortRepository.findAll(pageable)
                    .map(cohortMapper::toResponse);
            PaginationResponse<CohortResponse> response = paginationService.paginate(cohortPage);

            log.info("[FIND-ALL-COHORTS] Found cohorts, total={}, pages={}, current={}",
                    response.getTotalElements(), response.getTotalPages(), response.getCurrentPage());
            return response;

        } catch (Exception e) {
            log.error("[FIND-ALL-COHORTS] Failed to find cohorts, page={}, size={}, error={}",
                    page, pageSize, e.getMessage());
            throw new RuntimeException("Không thể lấy danh sách khóa học", e);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public List<CohortFindByNameResponse> findByName(CohortFindByNameRequest request) {
        log.info("[FIND-BY-NAME] Finding cohorts, name={}", request.getName());

        try {
            List<Cohort> cohorts = cohortRepository.findCohortByName(request.getName());

            if (cohorts.isEmpty()) {
                log.info("[FIND-BY-NAME] No cohorts found, name={}", request.getName());
                throw new ResourceNotFoundException("Cohort", "name", request.getName());
            }

            log.debug("[FIND-BY-NAME] Found {} cohorts, mapping", cohorts.size());

            List<CohortFindByNameResponse> responses = cohorts.stream()
                    .map(cohortMapper::toResponseFindByName)
                    .toList();

            log.info("[FIND-BY-NAME] Found cohorts, name={}, count={}",
                    request.getName(), responses.size());
            return responses;

        } catch (ResourceNotFoundException e) {
            throw e;
        } catch (Exception e) {
            log.error("[FIND-BY-NAME] Failed to find cohorts, name={}, error={}", request.getName(), e.getMessage());
            throw new RuntimeException("Không thể tìm khóa học theo tên", e);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public ProgramFindByCohortResponse findByProgramByCohortId(String cohortId) {
        log.info("[FIND-PROGRAM-BY-COHORT] Finding program, cohortId={}", cohortId);

        try {
            Cohort cohort = cohortRepository.findById(cohortId)
                    .orElseThrow(() -> {
                        log.error("[FIND-PROGRAM-BY-COHORT] Cohort not found, cohortId={}", cohortId);
                        return new ResourceNotFoundException("Cohort", "id", cohortId);
                    });

            if (cohort.getProgramVersionInfo() == null || cohort.getProgramVersionInfo().isEmpty()) {
                log.error("[FIND-PROGRAM-BY-COHORT] No program version info found for cohort, cohortId={}", cohortId);
                throw new ResourceNotFoundException("ProgramVersionInfo", "cohortId", cohortId);
            }
            
            String programVersionId = cohort.getProgramVersionInfo().get(0).getProgramVersionId();
            log.debug("[FIND-PROGRAM-BY-COHORT] Found cohort, retrieving program version, programVersionId={}", programVersionId);

            ProgramVersion programVersion = programVersionRepository.findById(programVersionId)
                    .orElseThrow(() -> {
                        log.error("[FIND-PROGRAM-BY-COHORT] Program version not found, programVersionId={}", programVersionId);
                        return new ResourceNotFoundException("ProgramVersion", "id", programVersionId);
                    });

            if (!programVersion.isActive()) {
                log.error("[FIND-PROGRAM-BY-COHORT] Program version is not active, programVersionId={}", programVersionId);
                throw new RuntimeException("Program version is not active: " + programVersionId);
            }

            log.debug("[FIND-PROGRAM-BY-COHORT] Found active program version, retrieving program, programId={}", programVersion.getProgramId());

            Program program = programRepository.findById(programVersion.getProgramId())
                    .orElseThrow(() -> {
                        log.error("[FIND-PROGRAM-BY-COHORT] Program not found, programId={}", programVersion.getProgramId());
                        return new ResourceNotFoundException("Program", "id", programVersion.getProgramId());
                    });

            ProgramFindByCohortResponse response = ProgramFindByCohortResponse.builder()
                    .id(program.getId())
                    .name(program.getName())
                    .degreeLevel(program.getDegreeLevel())
                    .track(program.getTrack())
                    .intakeYear(cohort.getIntakeYear())
                    .graduationYear(cohort.getGraduationYear())
                    .build();

            log.info("[FIND-PROGRAM-BY-COHORT] Found program, cohortId={}, programId={}", cohortId, program.getId());
            return response;

        } catch (ResourceNotFoundException e) {
            throw e;
        } catch (Exception e) {
            log.error("[FIND-PROGRAM-BY-COHORT] Failed to find program, cohortId={}, error={}", cohortId, e.getMessage());
            throw new RuntimeException("Không thể tìm chương trình theo khóa học", e);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public PaginationResponse<CohortResponse> search(
            Integer intakeFrom,
            Integer intakeTo,
            DegreeLevel degreeLevel,
            CohortStatus status,
            int page,
            int pageSize
    ) {
        log.info("[SEARCH-COHORTS] Searching cohorts, intake={}-{}, degree={}, status={}, page={}, size={}",
                intakeFrom, intakeTo, degreeLevel, status, page, pageSize);

        try {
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
                log.debug("[SEARCH-COHORTS] Found {} program versions for degree level", programVersionByDegreeLevel.size());

                List<String> versionIds = programVersionByDegreeLevel.stream()
                        .map(ProgramVersion::getId)
                        .toList();

                if (!versionIds.isEmpty()) {
                    crits.add(Criteria.where("program_version_info.program_version_id").in(versionIds));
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
            log.debug("[SEARCH-COHORTS] Total matching cohorts: {}", total);

            Pageable pageable = paginationService.createPageable(page, pageSize);
            q.with(pageable);

            List<Cohort> list = mongo.find(q, Cohort.class);
            Page<Cohort> pageCohorts = new PageImpl<>(list, pageable, total);

            PaginationResponse<CohortResponse> resp = paginationService.paginate(
                    pageCohorts.map(cohortMapper::toResponse)
            );

            log.info("[SEARCH-COHORTS] Found cohorts, total={}, pages={}, current={}",
                    resp.getTotalElements(), resp.getTotalPages(), resp.getCurrentPage());
            return resp;

        } catch (Exception e) {
            log.error("[SEARCH-COHORTS] Failed to search cohorts, error={}", e.getMessage());
            throw new RuntimeException("Không thể tìm kiếm khóa học", e);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public List<CohortSelectAllOptionResponse> selectAllOptions() {
        log.info("[SELECT-ALL-OPTIONS] Fetching cohort options");

        try {
            List<Cohort> cohorts = cohortRepository.findAllByStatusNot(CohortStatus.CLOSED);

            if (cohorts.isEmpty()) {
                log.info("[SELECT-ALL-OPTIONS] No cohorts found");
                throw new NotFoundException("Không tìm thấy khóa học nào để chọn");
            }

            log.debug("[SELECT-ALL-OPTIONS] Found {} cohorts", cohorts.size());

            List<CohortSelectAllOptionResponse> responses = cohortMapper.toSelectAllOptionResponse(cohorts);

            log.info("[SELECT-ALL-OPTIONS] Found options, count={}", responses.size());
            return responses;

        } catch (NotFoundException e) {
            throw e;
        } catch (Exception e) {
            log.error("[SELECT-ALL-OPTIONS] Failed to fetch options, error={}", e.getMessage());
            throw new RuntimeException("Không thể lấy danh sách tùy chọn khóa học", e);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public PaginationResponse<CohortFindByDegreeLevelResponse> findByDegreeLevel(DegreeLevel degreeLevel, int page, int pageSize) {
        log.info("[FIND-BY-DEGREE-LEVEL] Finding cohorts, degree={}, page={}, size={}",
                degreeLevel, page, pageSize);

        try {
            List<ProgramVersion> programVersions = programVersionRepository.findProgramVersionByDegreeLevel(degreeLevel);

            if (programVersions.isEmpty()) {
                log.info("[FIND-BY-DEGREE-LEVEL] No program versions found for degree level, degreeLevel={}", degreeLevel);
                return paginationService.paginate(Page.empty());
            }

            log.info("[FIND-BY-DEGREE-LEVEL] Found {} program versions, building criteria", programVersions.size());

            List<String> programVersionIds = programVersions.stream()
                    .map(ProgramVersion::getId)
                    .toList();

            Criteria criteria = Criteria.where("program_version_info.program_version_id").in(programVersionIds);
            Query query = new Query(criteria);

            long total = mongo.count(query, Cohort.class);
            log.info("[FIND-BY-DEGREE-LEVEL] Total matching cohorts: {}", total);

            Pageable pageable = paginationService.createPageable(page, pageSize);
            query.with(pageable);

            List<Cohort> cohorts = mongo.find(query, Cohort.class);

            if (cohorts.isEmpty()) {
                log.info("[FIND-BY-DEGREE-LEVEL] No cohorts found for degree level, degreeLevel={}", degreeLevel);
                return paginationService.paginate(Page.empty());
            }

            log.info("[FIND-BY-DEGREE-LEVEL] Found {} cohorts, mapping to responses", cohorts.size());

            Map<String, ProgramVersion> versionMap = programVersions.stream()
                    .collect(Collectors.toMap(ProgramVersion::getId, Function.identity()));

            List<CohortFindByDegreeLevelResponse> responses = cohorts.stream()
                    .map(cohort -> {
                        CohortFindByDegreeLevelResponse response = cohortMapper.toCohortFindByDegreeLevelResponse(cohort);
                        
                        if (cohort.getProgramVersionInfo() != null && !cohort.getProgramVersionInfo().isEmpty()) {
                            String programVersionId = cohort.getProgramVersionInfo().get(0).getProgramVersionId();
                            ProgramVersion version = versionMap.get(programVersionId);
                            if (version != null) {
                                response.setDegreeLevel(version.getDegreeLevel());
                                response.setMasterTrack(version.getTrack());
                            }
                        }
                        return response;
                    })
                    .toList();

            Page<CohortFindByDegreeLevelResponse> responsePage = new PageImpl<>(responses, pageable, total);
            PaginationResponse<CohortFindByDegreeLevelResponse> result = paginationService.paginate(responsePage);

            log.info("[FIND-BY-DEGREE-LEVEL] Found cohorts, degree={}, total={}, pages={}, current={}",
                    degreeLevel, result.getTotalElements(), result.getTotalPages(), result.getCurrentPage());
            return result;

        } catch (Exception e) {
            log.error("[FIND-BY-DEGREE-LEVEL] Failed to find cohorts, degree={}, error={}",
                    degreeLevel, e.getMessage());
            throw new RuntimeException("Không thể lấy danh sách khóa học theo bậc học", e);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public CohortStageTimingsResponse getStageTimings(String cohortId) {
        log.info("[GET-STAGE-TIMINGS] Getting timings, cohortId={}", cohortId);

        try {
            Cohort cohort = cohortRepository.findById(cohortId)
                    .orElseThrow(() -> new ResourceNotFoundException("Cohort", "id", cohortId));

            log.debug("[GET-STAGE-TIMINGS] Found cohort, name={}", cohort.getName());

            CohortStageTimingsResponse response = new CohortStageTimingsResponse();
            response.setCohortId(cohort.getId());
            response.setCohortName(cohort.getName());

            if (cohort.getProgramVersionInfo() != null) {
                List<ProgramVersionInfoResponse> programVersionInfoResponses = new ArrayList<>();

                for (ProgramVersionInfo programVersionInfo : cohort.getProgramVersionInfo()) {
                    ProgramVersionInfoResponse programVersionInfoResponse = new ProgramVersionInfoResponse();
                    programVersionInfoResponse.setProgramVersionId(programVersionInfo.getProgramVersionId());

                    LinkedHashMap<String, StageTimingResponse> stageTimingResponses = new LinkedHashMap<>();
                    for (Map.Entry<String, StageTiming> entry : programVersionInfo.getStageTimings().entrySet()) {
                        StageTiming stageTiming = entry.getValue();
                        StageTimingResponse stageTimingResponse = new StageTimingResponse();
                        stageTimingResponse.setLabel(stageTiming.getLabel());
                        stageTimingResponse.setStartDate(stageTiming.getStartDate());
                        stageTimingResponse.setEndDate(stageTiming.getEndDate());
                        stageTimingResponse.setNote(stageTiming.getNote());

                        stageTimingResponses.put(entry.getKey(), stageTimingResponse);
                    }
                    programVersionInfoResponse.setStageTimings(stageTimingResponses);
                    programVersionInfoResponses.add(programVersionInfoResponse);
                }

                response.setProgramVersionInfo(programVersionInfoResponses);
            }

            log.info("[GET-STAGE-TIMINGS] Found timings, cohortId={}, versions={}",
                    cohortId, response.getProgramVersionInfo() != null ? response.getProgramVersionInfo().size() : 0);
            return response;

        } catch (ResourceNotFoundException e) {
            throw e;
        } catch (Exception e) {
            log.error("[GET-STAGE-TIMINGS] Failed to get timings, cohortId={}, error={}",
                    cohortId, e.getMessage());
            throw new RuntimeException("Không thể lấy thông tin thời gian các giai đoạn", e);
        }
    }

    private List<ProgramVersionInfo> createMasterProgramVersionInfos() {
        Optional<ProgramVersion> applicationVersion = programVersionRepository
                .findFirstByActiveTrueAndDegreeLevelAndTrackOrderByCreatedAtDesc(
                        DegreeLevel.MASTER, MasterTrack.APPLICATION);
        Optional<ProgramVersion> researchVersion = programVersionRepository
                .findFirstByActiveTrueAndDegreeLevelAndTrackOrderByCreatedAtDesc(
                        DegreeLevel.MASTER, MasterTrack.RESEARCH);

        if (applicationVersion.isEmpty() || researchVersion.isEmpty()) {
            log.error("[CREATE-COHORT] Missing program versions for Master, application={}, research={}",
                    applicationVersion.isPresent(), researchVersion.isPresent());
            throw new ResourceNotFoundException("Active Program Version", "degreeLevel", "MASTER");
        }

        List<ProgramVersionInfo> programVersionInfos = new ArrayList<>();
        programVersionInfos.add(createProgramVersionInfo(applicationVersion.get()));
        programVersionInfos.add(createProgramVersionInfo(researchVersion.get()));
        
        log.debug("[CREATE-COHORT] Created Master program version infos, application={}, research={}", 
                applicationVersion.get().getId(), researchVersion.get().getId());
        
        return programVersionInfos;
    }

    private ProgramVersionInfo createDoctoralProgramVersionInfo(DegreeLevel degreeLevel) {
        Optional<ProgramVersion> versionOpt = programVersionRepository
                .findFirstByActiveTrueAndDegreeLevelAndTrackIsNullOrderByCreatedAtDesc(degreeLevel);

        if (versionOpt.isEmpty()) {
            log.error("[CREATE-COHORT] No active program version found, degreeLevel={}", degreeLevel);
            throw new ResourceNotFoundException("Active Program Version", "degreeLevel", degreeLevel.toString());
        }

        ProgramVersion selectedVersion = versionOpt.get();
        log.debug("[CREATE-COHORT] Found active program version, id={}", selectedVersion.getId());
        
        return createProgramVersionInfo(selectedVersion);
    }

    private ProgramVersionInfo createProgramVersionInfo(ProgramVersion programVersion) {
        Map<String, StageTiming> timings = new LinkedHashMap<>();
        programVersion.getStageMeta().forEach((stageKey, meta) -> {
            timings.put(stageKey, StageTiming.builder()
                    .label(meta.getLabel())
                    .startDate(null)
                    .endDate(null)
                    .note(null)
                    .build());
        });

        return ProgramVersionInfo.builder()
                .programVersionId(programVersion.getId())
                .stageTimings(timings)
                .build();
    }
}