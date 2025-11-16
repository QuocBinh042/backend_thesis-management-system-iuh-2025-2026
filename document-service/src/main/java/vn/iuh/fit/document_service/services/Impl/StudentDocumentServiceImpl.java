package vn.iuh.fit.document_service.services.Impl;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import vn.iuh.fit.document_service.dtos.PaginationResponse;
import vn.iuh.fit.document_service.dtos.student_document.request.StudentDocumentAssignCohortsRequest;
import vn.iuh.fit.document_service.dtos.student_document.request.StudentDocumentCreateRequest;
import vn.iuh.fit.document_service.dtos.student_document.request.StudentDocumentUpdateRequest;
import vn.iuh.fit.document_service.dtos.student_document.response.StudentDocumentResponse;
import vn.iuh.fit.document_service.entity.DocumentCategory;
import vn.iuh.fit.document_service.entity.StudentDocument;
import vn.iuh.fit.document_service.entity.StudentDocumentCohort;
import vn.iuh.fit.document_service.entity.StudentDocumentRole;
import vn.iuh.fit.document_service.enums.DegreeLevel;
import vn.iuh.fit.document_service.enums.EntityStatus;
import vn.iuh.fit.document_service.exceptions.NotFoundException;
import vn.iuh.fit.document_service.repository.DocumentCategoryRepository;
import vn.iuh.fit.document_service.repository.DocumentFileRepository;
import vn.iuh.fit.document_service.repository.StudentDocumentCohortRepository;
import vn.iuh.fit.document_service.repository.StudentDocumentRepository;
import vn.iuh.fit.document_service.repository.StudentDocumentRoleRepository;
import vn.iuh.fit.document_service.services.FileUploadService;
import vn.iuh.fit.document_service.services.StudentDocumentService;
import vn.iuh.fit.document_service.services.grpc.client.ThesisServiceGrpcClient;
import vn.iuh.fit.document_service.services.grpc.client.UserServiceGrpcClient;
import vn.iuh.fit.document_service.utils.DegreeLevelUtils;
import vn.iuh.fit.document_service.utils.UserContextUtil;
import vn.iuh.grpc.FetcherUserByIdRequest;
import vn.iuh.grpc.FetcherUserByIdResponse;

@Service
@RequiredArgsConstructor
@Slf4j
public class StudentDocumentServiceImpl implements StudentDocumentService {

        private final StudentDocumentRepository studentDocumentRepository;
        private final DocumentCategoryRepository documentCategoryRepository;
        private final StudentDocumentRoleRepository studentDocumentRoleRepository;
        private final StudentDocumentCohortRepository studentDocumentCohortRepository;
        private final DocumentFileRepository documentFileRepository;
        private final ThesisServiceGrpcClient thesisServiceGrpcClient;
        private final FileUploadService fileUploadService;
        private final UserServiceGrpcClient userServiceGrpcClient;
        private final UserContextUtil userContextUtil;

        @Override
        @Transactional
        public StudentDocumentResponse create(StudentDocumentCreateRequest request) {
                DocumentCategory category = documentCategoryRepository.findById(request.getCategoryId())
                                .orElseThrow(() -> new NotFoundException(
                                                "Không tìm thấy loại tài liệu với id: " + request.getCategoryId()));

                DegreeLevel degreeLevelEnum = DegreeLevelUtils.stringToDegreeLevel(request.getDegreeLevel());
                if (degreeLevelEnum == null) {
                        throw new IllegalArgumentException("Cấp độ không hợp lệ: " + request.getDegreeLevel());
                }

                StudentDocument document = StudentDocument.builder()
                                .title(request.getTitle())
                                .description(request.getDescription())
                                .category(category)
                                .degreeLevel(degreeLevelEnum)
                                .fileName(request.getFileName())
                                .fileUrl(request.getFileUrl())
                                .roles(new ArrayList<>())
                                .cohorts(new ArrayList<>())
                                .build();
                document.setStatus(EntityStatus.ACTIVE);

                StudentDocument saved = studentDocumentRepository.save(document);

                if (category.getRoles() != null && !category.getRoles().isEmpty()) {
                        List<StudentDocumentRole> roles = category.getRoles().stream()
                                        .map(catRole -> StudentDocumentRole.builder()
                                                        .studentDocument(saved)
                                                        .role(catRole.getRole())
                                                        .build())
                                        .collect(Collectors.toList());
                        studentDocumentRoleRepository.saveAll(roles);
                        saved.setRoles(roles);
                }

                if (request.getCohorts() != null && !request.getCohorts().isEmpty()) {
                        List<String> validatedCohorts = validateCohorts(request.getCohorts());
                        List<StudentDocumentCohort> cohorts = validatedCohorts.stream()
                                        .map(cohort -> StudentDocumentCohort.builder()
                                                        .studentDocument(saved)
                                                        .cohort(cohort)
                                                        .build())
                                        .collect(Collectors.toList());
                        studentDocumentCohortRepository.saveAll(cohorts);
                        saved.setCohorts(cohorts);
                }

                return mapToResponse(saved);
        }

        @Override
        @Transactional
        public StudentDocumentResponse update(UUID id, StudentDocumentUpdateRequest request) {
                StudentDocument document = studentDocumentRepository.findById(id)
                                .orElseThrow(() -> new NotFoundException("Không tìm thấy tài liệu với id: " + id));

                DocumentCategory category = documentCategoryRepository.findById(request.getCategoryId())
                                .orElseThrow(() -> new NotFoundException(
                                                "Không tìm thấy loại tài liệu với id: " + request.getCategoryId()));

                DegreeLevel degreeLevelEnum = DegreeLevelUtils.stringToDegreeLevel(request.getDegreeLevel());
                if (degreeLevelEnum == null) {
                        throw new IllegalArgumentException("Cấp độ không hợp lệ: " + request.getDegreeLevel());
                }

                document.setTitle(request.getTitle());
                document.setDescription(request.getDescription());
                document.setCategory(category);
                document.setDegreeLevel(degreeLevelEnum);
                document.setFileName(request.getFileName());
                document.setFileUrl(request.getFileUrl());

                List<String> newRoleNames = category.getRoles() != null && !category.getRoles().isEmpty()
                                ? category.getRoles().stream().map(catRole -> catRole.getRole())
                                                .collect(Collectors.toList())
                                : new ArrayList<>();
                List<StudentDocumentRole> existingRoles = new ArrayList<>(document.getRoles());

                for (StudentDocumentRole existingRole : existingRoles) {
                        if (!newRoleNames.contains(existingRole.getRole())) {
                                document.getRoles().remove(existingRole);
                        }
                }

                List<String> existingRoleNames = document.getRoles().stream()
                                .map(StudentDocumentRole::getRole)
                                .collect(Collectors.toList());

                for (String roleName : newRoleNames) {
                        if (!existingRoleNames.contains(roleName)) {
                                StudentDocumentRole newRole = StudentDocumentRole.builder()
                                                .studentDocument(document)
                                                .role(roleName)
                                                .build();
                                document.getRoles().add(newRole);
                        }
                }

                List<String> newCohortNames = request.getCohorts() != null && !request.getCohorts().isEmpty()
                                ? validateCohorts(request.getCohorts())
                                : new ArrayList<>();
                List<StudentDocumentCohort> existingCohorts = new ArrayList<>(document.getCohorts());

                for (StudentDocumentCohort existingCohort : existingCohorts) {
                        if (!newCohortNames.contains(existingCohort.getCohort())) {
                                document.getCohorts().remove(existingCohort);
                        }
                }

                List<String> existingCohortNames = document.getCohorts().stream()
                                .map(StudentDocumentCohort::getCohort)
                                .collect(Collectors.toList());

                for (String cohortName : newCohortNames) {
                        if (!existingCohortNames.contains(cohortName)) {
                                StudentDocumentCohort newCohort = StudentDocumentCohort.builder()
                                                .studentDocument(document)
                                                .cohort(cohortName)
                                                .build();
                                document.getCohorts().add(newCohort);
                        }
                }

                StudentDocument updated = studentDocumentRepository.save(document);
                return mapToResponse(updated);
        }

        @Override
        @Transactional
        public void delete(UUID id) {
                StudentDocument document = studentDocumentRepository.findById(id)
                                .orElseThrow(() -> new NotFoundException("Không tìm thấy tài liệu với id: " + id));
                // Xóa file vật lý & bản ghi DocumentFile trước để tránh lỗi ràng buộc FK
                try {
                        fileUploadService.deleteFileByDocumentId(id);
                } catch (Exception e) {
                        // log warning nhưng vẫn tiếp tục xóa document để tránh kẹt dữ liệu
                        log.warn("Không thể xóa file cho tài liệu {}: {}", id, e.getMessage());
                }
                studentDocumentRepository.delete(document);
        }

        @Override
        @Transactional(readOnly = true)
        public StudentDocumentResponse findById(UUID id) {
                StudentDocument document = studentDocumentRepository.findById(id)
                                .orElseThrow(() -> new NotFoundException("Không tìm thấy tài liệu với id: " + id));
                return mapToResponse(document);
        }

        @Override
        @Transactional(readOnly = true)
        public PaginationResponse<StudentDocumentResponse> findAll(String keyword, UUID categoryId, EntityStatus status,
                        String degreeLevel, String cohortId, int page, int size) {
                Pageable pageable = PageRequest.of(page - 1, size);
                String searchKeyword = (keyword != null && !keyword.trim().isEmpty()) ? keyword.trim() : null;

                DegreeLevel degreeLevelEnum = null;
                if (degreeLevel != null && !degreeLevel.trim().isEmpty()) {
                        degreeLevelEnum = DegreeLevelUtils.stringToDegreeLevel(degreeLevel);
                }

                String searchCohortId = cohortId;
                if (cohortId != null && !cohortId.trim().isEmpty()) {
                        var cohortResponse = thesisServiceGrpcClient.findCohortById(cohortId);
                        if (cohortResponse != null && cohortResponse.getName() != null
                                        && !cohortResponse.getName().isEmpty()) {
                                searchCohortId = cohortResponse.getName();
                        }
                }

                Page<StudentDocument> pageResult = studentDocumentRepository.searchDocuments(
                                searchKeyword, categoryId, status, degreeLevelEnum, searchCohortId, pageable);

                List<StudentDocumentResponse> content = pageResult.getContent().stream()
                                .map(this::mapToResponse)
                                .collect(Collectors.toList());

                return PaginationResponse.<StudentDocumentResponse>builder()
                                .total(pageResult.getTotalElements())
                                .page(page)
                                .size(size)
                                .content(content)
                                .build();
        }

        @Override
        @Transactional
        public StudentDocumentResponse toggleStatus(UUID id, EntityStatus status) {
                StudentDocument document = studentDocumentRepository.findById(id)
                                .orElseThrow(() -> new NotFoundException("Không tìm thấy tài liệu với id: " + id));
                document.setStatus(status);
                StudentDocument updated = studentDocumentRepository.save(document);
                return mapToResponse(updated);
        }

        @Override
        @Transactional
        public StudentDocumentResponse copy(UUID id) {
                StudentDocument original = studentDocumentRepository.findById(id)
                                .orElseThrow(() -> new NotFoundException("Không tìm thấy tài liệu với id: " + id));

                StudentDocument copy = StudentDocument.builder()
                                .title(original.getTitle() + " (bản sao)")
                                .description(original.getDescription())
                                .category(original.getCategory())
                                .degreeLevel(original.getDegreeLevel())
                                .fileName(original.getFileName())
                                .fileUrl(original.getFileUrl())
                                .roles(new ArrayList<>())
                                .cohorts(new ArrayList<>())
                                .build();
                copy.setStatus(original.getStatus());

                StudentDocument saved = studentDocumentRepository.save(copy);

                if (original.getRoles() != null && !original.getRoles().isEmpty()) {
                        List<StudentDocumentRole> roles = original.getRoles().stream()
                                        .map(role -> StudentDocumentRole.builder()
                                                        .studentDocument(saved)
                                                        .role(role.getRole())
                                                        .build())
                                        .collect(Collectors.toList());
                        studentDocumentRoleRepository.saveAll(roles);
                        saved.setRoles(roles);
                }

                return mapToResponse(saved);
        }

        @Override
        @Transactional
        public StudentDocumentResponse assignCohorts(UUID id, StudentDocumentAssignCohortsRequest request) {
                StudentDocument document = studentDocumentRepository.findById(id)
                                .orElseThrow(() -> new NotFoundException("Không tìm thấy tài liệu với id: " + id));

                studentDocumentCohortRepository.deleteByStudentDocumentId(id);
                document.getCohorts().clear();

                if (request.getCohorts() != null && !request.getCohorts().isEmpty()) {
                        List<String> validatedCohorts = validateCohorts(request.getCohorts());

                        List<StudentDocumentCohort> cohorts = validatedCohorts.stream()
                                        .map(cohort -> StudentDocumentCohort.builder()
                                                        .studentDocument(document)
                                                        .cohort(cohort)
                                                        .build())
                                        .collect(Collectors.toList());
                        studentDocumentCohortRepository.saveAll(cohorts);
                        document.setCohorts(cohorts);
                }

                StudentDocument updated = studentDocumentRepository.save(document);
                return mapToResponse(updated);
        }

        @Override
        @Transactional(readOnly = true)
        public List<StudentDocumentResponse> findAllByCategoryId(UUID categoryId) {
                List<StudentDocument> documents = studentDocumentRepository.findByCategoryId(categoryId);
                return documents.stream()
                                .map(this::mapToResponse)
                                .collect(Collectors.toList());
        }

        private StudentDocumentResponse mapToResponse(StudentDocument document) {
                List<String> roles = document.getRoles() != null
                                ? document.getRoles().stream()
                                                .map(StudentDocumentRole::getRole)
                                                .collect(Collectors.toList())
                                : new ArrayList<>();

                List<String> cohorts = document.getCohorts() != null
                                ? document.getCohorts().stream()
                                                .map(StudentDocumentCohort::getCohort)
                                                .collect(Collectors.toList())
                                : new ArrayList<>();

                UUID fileId = documentFileRepository.findByStudentDocumentId(document.getId())
                                .map(file -> file.getId())
                                .orElse(null);

                return StudentDocumentResponse.builder()
                                .id(document.getId())
                                .title(document.getTitle())
                                .description(document.getDescription())
                                .categoryId(document.getCategory().getId())
                                .categoryName(document.getCategory().getName())
                                .degreeLevel(document.getDegreeLevel() != null ? document.getDegreeLevel().name()
                                                : null)
                                .roles(roles)
                                .cohorts(cohorts)
                                .status(document.getStatus() != null ? document.getStatus().name().toLowerCase() : null)
                                .fileName(document.getFileName())
                                .fileUrl(document.getFileUrl())
                                .fileId(fileId)
                                .createdAt(document.getCreatedAt())
                                .build();
        }

        private List<String> validateCohorts(List<String> cohortIds) {
                List<String> validatedCohorts = new ArrayList<>();
                for (String cohort : cohortIds) {
                        if (cohort == null || cohort.trim().isEmpty()) {
                                continue;
                        }

                        String cohortId = cohort.trim();
                        var cohortResponse = thesisServiceGrpcClient.findCohortById(cohortId);
                        if (cohortResponse != null && cohortResponse.getId() != null
                                        && !cohortResponse.getId().isEmpty()) {
                                validatedCohorts.add(cohortResponse.getName() != null
                                                && !cohortResponse.getName().isEmpty()
                                                                ? cohortResponse.getName()
                                                                : cohortId);
                        } else {
                                validatedCohorts.add(cohortId);
                        }
                }
                return validatedCohorts;
        }

        @Override
        @Transactional(readOnly = true)
        public PaginationResponse<StudentDocumentResponse> findMyDocuments(String keyword, UUID categoryId,
                        String cohortId, int page, int size) {
                FetcherUserByIdResponse userInfo = userContextUtil.getCurrentUserInfo();
                if (userInfo == null || userInfo.getId().isEmpty()) {
                        throw new vn.iuh.fit.document_service.exceptions.AuthenticationException(
                                        "Bạn cần đăng nhập để xem biểu mẫu");
                }

                Pageable pageable = PageRequest.of(page - 1, size);
                String searchKeyword = (keyword != null && !keyword.trim().isEmpty()) ? keyword.trim() : null;

                DegreeLevel degreeLevel = null;
                String userRole = null;
                for (String role : userInfo.getRolesList()) {
                        if ("STUDENT_MASTER".equals(role)) {
                                degreeLevel = DegreeLevel.MASTER;
                                userRole = role;
                                break;
                        } else if ("STUDENT_DOCTORAL".equals(role)) {
                                degreeLevel = DegreeLevel.DOCTORAL;
                                userRole = role;
                                break;
                        }
                }

                String searchCohortId = (cohortId != null && !cohortId.trim().isEmpty()) ? cohortId
                                : (userInfo.getCohortId() != null && !userInfo.getCohortId().isEmpty()
                                                ? userInfo.getCohortId()
                                                : null);

                String searchCohortName = null;
                if (searchCohortId != null && !searchCohortId.trim().isEmpty()) {
                        try {
                                var cohortResponse = thesisServiceGrpcClient.findCohortById(searchCohortId);
                                if (cohortResponse != null && cohortResponse.getName() != null
                                                && !cohortResponse.getName().isEmpty()) {
                                        searchCohortName = cohortResponse.getName();
                                } else {
                                        searchCohortName = searchCohortId;
                                }
                        } catch (Exception e) {
                                log.warn("Could not fetch cohort name for ID: {}", searchCohortId);
                                searchCohortName = searchCohortId;
                        }
                }

                Page<StudentDocument> pageResult = studentDocumentRepository.searchDocumentsForStudent(
                                searchKeyword, categoryId, EntityStatus.ACTIVE, degreeLevel, userRole,
                                searchCohortName, pageable);

                List<StudentDocumentResponse> content = pageResult.getContent().stream()
                                .map(this::mapToResponse)
                                .collect(Collectors.toList());

                return PaginationResponse.<StudentDocumentResponse>builder()
                                .total(pageResult.getTotalElements())
                                .page(page)
                                .size(size)
                                .content(content)
                                .build();
        }
}
