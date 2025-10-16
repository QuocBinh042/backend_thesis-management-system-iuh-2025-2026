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
import vn.fit.iuh.thesis_service.dtos.response.common.DeleteResponse;
import vn.fit.iuh.thesis_service.dtos.response.common.PaginationResponse;
import vn.fit.iuh.thesis_service.exceptions.DuplicateResourceException;
import vn.fit.iuh.thesis_service.exceptions.ResourceNotFoundException;
import vn.fit.iuh.thesis_service.exceptions.ValidationException;
import vn.fit.iuh.thesis_service.mappers.academic.FacultyMapper;
import vn.fit.iuh.thesis_service.repositories.academic.FacultyRepository;
import vn.fit.iuh.thesis_service.services.PaginationService;
import vn.fit.iuh.thesis_service.utils.UserContextUtil;
import vn.iuh.grpc.CheckUsersExistByFacultyIdRequest;
import vn.iuh.grpc.CheckUsersExistByFacultyIdResponse;
import vn.iuh.grpc.StudentServiceGrpc;
import net.devh.boot.grpc.client.inject.GrpcClient;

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
    
    @GrpcClient("identity-service")
    private StudentServiceGrpc.StudentServiceBlockingStub userGrpcClient;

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
    public DeleteResponse delete(String id) {
        log.info("[DELETE-FACULTY] Deleting faculty, id={}", id);

        try {
            Faculty faculty = facultyRepository.findById(id)
                    .orElse(null);
            
            if (faculty == null) {
                log.error("[DELETE-FACULTY] Faculty not found, id={}", id);
                return DeleteResponse.builder()
                        .success(false)
                        .canDelete(false)
                        .message("Không tìm thấy khoa")
                        .reason("Faculty not found")
                        .build();
            }

            // Check if faculty has any majors
            if (faculty.getMajors() != null && !faculty.getMajors().isEmpty()) {
                log.warn("[DELETE-FACULTY] Cannot delete faculty, majors exist, id={}", id);
                return DeleteResponse.builder()
                        .success(false)
                        .canDelete(false)
                        .message("Không thể xóa khoa")
                        .reason("Vẫn còn chuyên ngành thuộc khoa này")
                        .build();
            }

            try {
                CheckUsersExistByFacultyIdRequest request = CheckUsersExistByFacultyIdRequest.newBuilder()
                        .setFacultyId(id)
                        .build();
                CheckUsersExistByFacultyIdResponse response = userGrpcClient.checkUsersExistByFacultyId(request);
                
                if (response.getExists()) {
                    log.warn("[DELETE-FACULTY] Cannot delete faculty, users exist, id={}", id);
                    return DeleteResponse.builder()
                            .success(false)
                            .canDelete(false)
                            .message("Không thể xóa khoa")
                            .reason("Vẫn còn người dùng đang sử dụng khoa này")
                            .build();
                }
            } catch (Exception e) {
                log.error("[DELETE-FACULTY] Error checking users, id={}, error={}", id, e.getMessage());
                return DeleteResponse.builder()
                        .success(false)
                        .canDelete(false)
                        .message("Không thể kiểm tra người dùng")
                        .reason("Lỗi khi kiểm tra người dùng đang sử dụng khoa")
                        .build();
            }

            facultyRepository.deleteById(id);
            log.info("[DELETE-FACULTY] Deleted faculty, id={}", id);
            
            return DeleteResponse.builder()
                    .success(true)
                    .canDelete(true)
                    .message("Xóa khoa thành công")
                    .reason("")
                    .build();

        } catch (Exception e) {
            log.error("[DELETE-FACULTY] Failed to delete faculty, id={}, error={}", id, e.getMessage());
            return DeleteResponse.builder()
                    .success(false)
                    .canDelete(false)
                    .message("Không thể xóa khoa")
                    .reason("Có lỗi xảy ra khi xóa khoa")
                    .build();
        }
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