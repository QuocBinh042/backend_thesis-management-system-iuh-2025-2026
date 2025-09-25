package vn.fit.iuh.thesis_service.services.academic;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import vn.fit.iuh.thesis_service.domain.academic.Faculty;
import vn.fit.iuh.thesis_service.dtos.request.academic.FacultyFindByNameRequest;
import vn.fit.iuh.thesis_service.dtos.request.academic.FacultyRequest;
import vn.fit.iuh.thesis_service.dtos.response.academic.FacultyFindByNameResponse;
import vn.fit.iuh.thesis_service.dtos.response.academic.FacultyResponse;
import vn.fit.iuh.thesis_service.dtos.response.academic.FacultySelectOptionsResponse;
import vn.fit.iuh.thesis_service.dtos.response.academic.PaginationResponse;
import vn.fit.iuh.thesis_service.exceptions.DuplicateResourceException;
import vn.fit.iuh.thesis_service.exceptions.ResourceNotFoundException;
import vn.fit.iuh.thesis_service.exceptions.ValidationException;
import vn.fit.iuh.thesis_service.mappers.academic.FacultyMapper;
import vn.fit.iuh.thesis_service.repositories.academic.FacultyRepository;
import vn.fit.iuh.thesis_service.services.PaginationService;
import vn.fit.iuh.thesis_service.utils.UserContextUtil;

import java.util.*;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file FacultyServiceImpl.java
 * @date 6/12/2025 3:11 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City
 *            (IUH). All rights reserved.
 * @since 1.0
 */

@Slf4j
@Service
@RequiredArgsConstructor
public class FacultyServiceImpl implements FacultyService {
    private final FacultyRepository facultyRepository;
    private final FacultyMapper facultyMapper;
    private final UserContextUtil userContextUtil;

    private final PaginationService paginationService;

    @Override
    public FacultyResponse create(FacultyRequest request) {
        if (facultyRepository.existsByCode(request.getCode())) {
            throw new DuplicateResourceException("Faculty", "code", request.getCode());
        }

        if (facultyRepository.existsByName(request.getName())) {
            throw new DuplicateResourceException("Faculty", "name", request.getName());
        }

        Faculty entity = facultyMapper.toEntity(request);
        entity = facultyRepository.save(entity);

        return facultyMapper.toResponse(entity);
    }

    @Override
    public FacultyResponse update(String id, FacultyRequest request) {
        Faculty entity = facultyRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Faculty", "id", id));

        if (!entity.getCode().equals(request.getCode()) &&
                facultyRepository.existsByCode(request.getCode())) {
            throw new DuplicateResourceException("Faculty", "code", request.getCode());
        }

        if (!entity.getName().equals(request.getName()) &&
                facultyRepository.existsByName(request.getName())) {
            throw new DuplicateResourceException("Faculty", "name", request.getName());
        }

        facultyMapper.updateEntity(entity, request);
        entity = facultyRepository.save(entity);

        return facultyMapper.toResponse(entity);
    }

    @Override
    public void delete(String id) {
        Faculty faculty = facultyRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Faculty", "id", id));

        // Check if faculty has any majors
        if (faculty.getMajors() != null && !faculty.getMajors().isEmpty()) {
            List<Map<String, String>> errors = new ArrayList<>();
            Map<String, String> error = new HashMap<>();
            error.put("field", "majors");
            error.put("error", "Không thể xóa khoa vì đang có ngành học");
            errors.add(error);
            throw new ValidationException("Không thể xóa khoa", errors);
        }

        facultyRepository.deleteById(id);
    }

    @Override
    public FacultyResponse findById(String id) {
        return facultyRepository.findById(id)
                .map(facultyMapper::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException("Faculty", "id", id));
    }

    @Override
    public PaginationResponse<FacultyResponse> findAll(int page, int pageSize) {
        Pageable pageable = paginationService.createPageable(page, pageSize);
        Page<Faculty> facultyPage = facultyRepository.findAll(pageable);
        return paginationService.paginate(facultyPage.map(facultyMapper::toResponse));
    }

    @Override
    public PaginationResponse<FacultyResponse> search(Boolean isActive, String keyword, int page, int pageSize) {
        log.info("Searching faculties with isActive: {}, keyword: {}, page: {}, size: {}", isActive, keyword, page,
                pageSize);
        Pageable pageable = paginationService.createPageable(page, pageSize);

        Page<Faculty> facultyPage;
        if (isActive != null && keyword != null && !keyword.trim().isEmpty()) {
            facultyPage = facultyRepository.findByIsActiveAndCodeContainingIgnoreCaseOrNameContainingIgnoreCase(
                    isActive, keyword, keyword, pageable);
        } else if (isActive != null) {
            facultyPage = facultyRepository.findByIsActive(isActive, pageable);
        } else if (keyword != null && !keyword.trim().isEmpty()) {
            facultyPage = facultyRepository.search(keyword, pageable);
        } else {
            facultyPage = facultyRepository.findAll(pageable);
        }

        return paginationService.paginate(facultyPage.map(facultyMapper::toResponse));
    }

    @Override
    public List<FacultySelectOptionsResponse> findSelectOptions() {
        log.info("Finding faculty select options");

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        log.info("Authentication: {}", auth);

        String effectiveFacultyId = userContextUtil.getCurrentUserFacultyId();

        log.info("effectiveFacultyId: {}", effectiveFacultyId);

        if (!effectiveFacultyId.isEmpty()) {
            return Collections.emptyList();
        }

        List<Faculty> faculties = facultyRepository.findAll();

        if (faculties.isEmpty()) {
            log.warn("No faculties found in database");
            return Collections.emptyList();
        }

        log.info("Found {} faculties for select options", faculties.size());
        return facultyMapper.toSelectOptionsResponse(faculties);
    }

    @Override
    public FacultyFindByNameResponse findByName(FacultyFindByNameRequest facultyFindByNameRequest) {
        log.info("Faculty found: {}", facultyFindByNameRequest.getName());
        return facultyRepository.findByNameIgnoreCase(facultyFindByNameRequest.getName())
                .map(facultyMapper::toResponseFindByName)
                .orElseThrow(() -> new RuntimeException("Faculty not found"));
    }
}