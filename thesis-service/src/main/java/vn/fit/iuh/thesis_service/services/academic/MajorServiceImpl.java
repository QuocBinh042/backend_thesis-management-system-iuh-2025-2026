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
import vn.fit.iuh.thesis_service.domain.academic.Major;
import vn.fit.iuh.thesis_service.dtos.request.academic.MajorRequest;
import vn.fit.iuh.thesis_service.dtos.response.academic.*;
import vn.fit.iuh.thesis_service.dtos.response.common.PaginationResponse;
import vn.fit.iuh.thesis_service.exceptions.ResourceNotFoundException;
import vn.fit.iuh.thesis_service.mappers.academic.MajorMapper;
import vn.fit.iuh.thesis_service.repositories.academic.MajorRepository;
import vn.fit.iuh.thesis_service.services.PaginationService;
import vn.fit.iuh.thesis_service.utils.UserContextUtil;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file MajorServiceImpl.java
 * @date 6/11/2025 3:07 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City
 *            (IUH). All rights reserved.
 * @since 1.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MajorServiceImpl implements MajorService {
    private final MajorRepository majorRepository;
    private final MajorMapper majorMapper;
    private final PaginationService paginationService;
    private final FacultyService facultyService;
    private final MongoTemplate mongo;
    private final UserContextUtil userContextUtil;

    @Override
    public MajorResponse create(MajorRequest request) {
        if (majorRepository.findByCode(request.getCode()) != null) {
            throw new IllegalArgumentException("Major with code " + request.getCode() + " already exists");
        }

        FacultyResponse facultyResponse = facultyService.findById(request.getFacultyId());
        if (facultyResponse == null) {
            throw new ResourceNotFoundException("Faculty", "facultyId", request.getFacultyId());
        }

        Major major = majorMapper.toEntity(request);
        major.setFacultyName(facultyResponse.getName());

        major = majorRepository.save(major);
        MajorResponse response = majorMapper.toResponse(major);
        log.info("Created major: {}", response);
        return response;
    }

    @Override
    public MajorResponse update(String id, MajorRequest request) {
        Major major = majorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Major", "id", id));

        FacultyResponse facultyResponse = facultyService.findById(request.getFacultyId());
        if (facultyResponse == null) {
            throw new ResourceNotFoundException("Faculty", "facultyId", request.getFacultyId());
        }

        Major existingWithCode = majorRepository.findByCode(request.getCode());
        if (existingWithCode != null && !existingWithCode.getId().equals(id)) {
            throw new IllegalArgumentException("Major with code " + request.getCode() + " already exists");
        }

        majorMapper.updateEntity(major, request);
        major.setFacultyName(facultyResponse.getName());
        major = majorRepository.save(major);
        MajorResponse response = majorMapper.toResponse(major);
        log.info("Updated major: {}", response);
        return response;
    }

    @Override
    public void delete(String id) {
        if (!majorRepository.existsById(id)) {
            throw new ResourceNotFoundException("Major", "id", id);
        }
        majorRepository.deleteById(id);
        log.info("Deleted major with id: {}", id);
    }

    @Override
    public MajorResponse findById(String id) {
        Major major = majorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Major", "id", id));
        MajorResponse response = majorMapper.toResponse(major);
        log.info("Found major by id: {}", response);
        return response;
    }

    @Override
    public MajorResponse findByCode(String code) {
        Major major = majorRepository.findByCode(code);
        if (major == null) {
            throw new ResourceNotFoundException("Major", "code", code);
        }
        MajorResponse response = majorMapper.toResponse(major);
        log.info("Found major by code: {}", response);
        return response;
    }

    @Override
    public PaginationResponse<MajorResponse> findAll(int page, int pageSize) {
        Pageable pageable = paginationService.createPageable(page, pageSize);
        Page<Major> majors = majorRepository.findAll(pageable);
        PaginationResponse<MajorResponse> response = paginationService.paginate(majors.map(majorMapper::toResponse));
        log.info("Listed majors with pagination: page={}, size={}, total={}", page, pageSize,
                response.getTotalElements());
        return response;
    }

    @Override
    public PaginationResponse<MajorResponse> findByFaculty(String facultyId, int page, int pageSize) {
        Pageable pageable = paginationService.createPageable(page, pageSize);

        String effectiveFacultyId = (facultyId != null && !facultyId.isBlank())
                ? facultyId
                : userContextUtil.getCurrentUserFacultyId();

        Page<Major> majors;

        if (effectiveFacultyId == null || effectiveFacultyId.isBlank()) {
            majors = majorRepository.findAll(pageable);
            log.info("Listed all majors with total={}", majors.getTotalElements());
        } else {
            majors = majorRepository.findByFacultyId(effectiveFacultyId, pageable);
            log.info("Listed majors by facultyId={} with total={}", effectiveFacultyId, majors.getTotalElements());
        }

        return paginationService.paginate(
                majors.map(majorMapper::toResponse));
    }

    @Override
    public PaginationResponse<MajorResponse> findByIsActive(Boolean isActive, int page, int pageSize) {
        Pageable pageable = paginationService.createPageable(page, pageSize);
        Page<Major> majors = majorRepository.findByIsActive(isActive, pageable);
        PaginationResponse<MajorResponse> response = paginationService.paginate(majors.map(majorMapper::toResponse));
        log.info("Listed majors by isActive={} with total={}", isActive, response.getTotalElements());
        return response;
    }

    @Override
    public PaginationResponse<MajorResponse> search(String keyword, int page, int pageSize) {
        return null;
    }

    @Override
    public PaginationResponse<MajorResponse> search(Boolean isActive,
            String keyword,
            String facultyId,
            String facultyCode,
            int page,
            int pageSize) {
        List<Criteria> crits = new ArrayList<>();
        if (isActive != null) {
            crits.add(Criteria.where("isActive").is(isActive));
        }
        if (keyword != null && !keyword.trim().isEmpty()) {
            Pattern rx = Pattern.compile(Pattern.quote(keyword.trim()), Pattern.CASE_INSENSITIVE);
            crits.add(new Criteria().orOperator(
                    Criteria.where("code").regex(rx),
                    Criteria.where("name").regex(rx)));
        }
        if (facultyId != null && !facultyId.isEmpty()) {
            crits.add(Criteria.where("facultyId").is(facultyId));
        }
        if (facultyCode != null && !facultyCode.isEmpty()) {
            crits.add(Criteria.where("facultyCode").is(facultyCode));
        }

        Query q = new Query();
        if (!crits.isEmpty()) {
            q.addCriteria(new Criteria().andOperator(crits.toArray(new Criteria[0])));
        }

        long total = mongo.count(q, Major.class);
        Pageable pageable = paginationService.createPageable(page, pageSize);
        q.with(pageable);

        List<Major> majors = mongo.find(q, Major.class);
        Page<Major> pageMajors = new PageImpl<>(majors, pageable, total);

        PaginationResponse<MajorResponse> response = paginationService.paginate(
                pageMajors.map(majorMapper::toResponse));
        log.info("Search majors result: total={}, page={}, size={}", total, page, pageSize);
        return response;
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

    @Override
    public List<MajorResponse> findByCodeOrName(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            throw new IllegalArgumentException("Keyword must not be empty");
        }
        List<Major> majors = majorRepository.findByCodeIgnoreCaseOrNameIgnoreCase(keyword.trim());
        if (majors.isEmpty()) {
            throw new ResourceNotFoundException("Major", "codeOrName", keyword);
        }
        return majors.stream()
                .map(majorMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<MajorSelectOptionsResponse> findSelectOptions() {
        String effectiveFacultyId = userContextUtil.getCurrentUserFacultyId();
        List<Major> majors;
        if (effectiveFacultyId == null || effectiveFacultyId.isEmpty()) {
            majors = majorRepository.findAll();
        } else
            majors = majorRepository.findByFacultyId(effectiveFacultyId);
        List<MajorSelectOptionsResponse> items = majors.stream()
                .map(majorMapper::toSelectOptionsResponse)
                .collect(Collectors.toList());
        log.info("Listed all majors, total={}", items.size());
        return items;
    }

    @Override
    public List<MajorSelectOptionsResponse> findActiveSelectOptions() {
        String effectiveFacultyId = userContextUtil.getCurrentUserFacultyId();
        log.info("Effective facultyId for current" + " user: {}", effectiveFacultyId);
        List<Major> majors;
        if (effectiveFacultyId == null || effectiveFacultyId.isEmpty()) {
            majors = majorRepository.findByIsActive(true);
        } else
            majors = majorRepository.findByFacultyIdAndActive(effectiveFacultyId, true);
        List<MajorSelectOptionsResponse> items = majors.stream()
                .map(majorMapper::toSelectOptionsResponse)
                .toList();

        log.info("Listed all active majors, total={}", items.size());
        return items;
    }
}
