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
import vn.iuh.fit.document_service.dtos.PaginationResponse;
import vn.iuh.fit.document_service.dtos.document_category.request.DocumentCategoryCreateRequest;
import vn.iuh.fit.document_service.dtos.document_category.request.DocumentCategoryUpdateRequest;
import vn.iuh.fit.document_service.dtos.document_category.response.DocumentCategoryResponse;
import vn.iuh.fit.document_service.entity.DocumentCategory;
import vn.iuh.fit.document_service.entity.DocumentCategoryRole;
import vn.iuh.fit.document_service.enums.DegreeLevel;
import vn.iuh.fit.document_service.enums.EntityStatus;
import vn.iuh.fit.document_service.exceptions.NotFoundException;
import vn.iuh.fit.document_service.repository.DocumentCategoryRepository;
import vn.iuh.fit.document_service.repository.DocumentCategoryRoleRepository;
import vn.iuh.fit.document_service.services.DocumentCategoryService;
import vn.iuh.fit.document_service.utils.DegreeLevelUtils;

@Service
@RequiredArgsConstructor
public class DocumentCategoryServiceImpl implements DocumentCategoryService {

        private final DocumentCategoryRepository documentCategoryRepository;
        private final DocumentCategoryRoleRepository documentCategoryRoleRepository;

        @Override
        @Transactional
        public DocumentCategoryResponse create(DocumentCategoryCreateRequest request) {
                validateRoles(request.getRoles());
                
                DegreeLevel degreeLevelEnum = DegreeLevelUtils.stringToDegreeLevel(request.getDegreeLevel());
                if (degreeLevelEnum == null) {
                        throw new IllegalArgumentException("Cấp độ không hợp lệ: " + request.getDegreeLevel());
                }
                
                DocumentCategory category = DocumentCategory.builder()
                                .name(request.getName())
                                .description(request.getDescription())
                                .degreeLevel(degreeLevelEnum)
                                .roles(new ArrayList<>())
                                .build();
                category.setStatus(EntityStatus.ACTIVE);

                DocumentCategory saved = documentCategoryRepository.save(category);

                if (request.getRoles() != null && !request.getRoles().isEmpty()) {
                        List<DocumentCategoryRole> roles = request.getRoles().stream()
                                        .map(role -> DocumentCategoryRole.builder()
                                                        .category(saved)
                                                        .role(role)
                                                        .build())
                                        .collect(Collectors.toList());
                        documentCategoryRoleRepository.saveAll(roles);
                        saved.setRoles(roles);
                }

                return mapToResponse(saved);
        }

        @Override
        @Transactional
        public DocumentCategoryResponse update(UUID id, DocumentCategoryUpdateRequest request) {
                validateRoles(request.getRoles());
                
                DegreeLevel degreeLevelEnum = DegreeLevelUtils.stringToDegreeLevel(request.getDegreeLevel());
                if (degreeLevelEnum == null) {
                        throw new IllegalArgumentException("Cấp độ không hợp lệ: " + request.getDegreeLevel());
                }
                
                DocumentCategory category = documentCategoryRepository.findById(id)
                                .orElseThrow(() -> new NotFoundException("Không tìm thấy loại tài liệu với id: " + id));

                category.setName(request.getName());
                category.setDescription(request.getDescription());
                category.setDegreeLevel(degreeLevelEnum);

                List<String> newRoleNames = request.getRoles() != null ? request.getRoles() : new ArrayList<>();
                List<DocumentCategoryRole> existingRoles = new ArrayList<>(category.getRoles());

                for (DocumentCategoryRole existingRole : existingRoles) {
                        if (!newRoleNames.contains(existingRole.getRole())) {
                                category.getRoles().remove(existingRole);
                        }
                }

                List<String> existingRoleNames = category.getRoles().stream()
                                .map(DocumentCategoryRole::getRole)
                                .collect(Collectors.toList());

                for (String roleName : newRoleNames) {
                        if (!existingRoleNames.contains(roleName)) {
                                DocumentCategoryRole newRole = DocumentCategoryRole.builder()
                                                .category(category)
                                                .role(roleName)
                                                .build();
                                category.getRoles().add(newRole);
                        }
                }

                DocumentCategory updated = documentCategoryRepository.save(category);
                return mapToResponse(updated);
        }

        @Override
        @Transactional
        public void delete(UUID id) {
                DocumentCategory category = documentCategoryRepository.findById(id)
                                .orElseThrow(() -> new NotFoundException("Không tìm thấy loại tài liệu với id: " + id));
                documentCategoryRepository.delete(category);
        }

        @Override
        @Transactional(readOnly = true)
        public DocumentCategoryResponse findById(UUID id) {
                DocumentCategory category = documentCategoryRepository.findById(id)
                                .orElseThrow(() -> new NotFoundException("Không tìm thấy loại tài liệu với id: " + id));
                return mapToResponse(category);
        }

        @Override
        @Transactional(readOnly = true)
        public PaginationResponse<DocumentCategoryResponse> findAll(String keyword, EntityStatus status, String degreeLevel,
                        int page, int size) {
                Pageable pageable = PageRequest.of(page - 1, size);
                String searchKeyword = (keyword != null && !keyword.trim().isEmpty()) ? keyword.trim() : null;
                EntityStatus searchStatus = status;
                
                DegreeLevel degreeLevelEnum = null;
                if (degreeLevel != null && !degreeLevel.trim().isEmpty()) {
                        degreeLevelEnum = DegreeLevelUtils.stringToDegreeLevel(degreeLevel);
                }

                Page<DocumentCategory> pageResult = documentCategoryRepository.searchCategories(
                                searchKeyword, searchStatus, degreeLevelEnum, pageable);

                List<DocumentCategoryResponse> content = pageResult.getContent().stream()
                                .map(this::mapToResponse)
                                .collect(Collectors.toList());

                return PaginationResponse.<DocumentCategoryResponse>builder()
                                .total(pageResult.getTotalElements())
                                .page(page)
                                .size(size)
                                .content(content)
                                .build();
        }

        @Override
        @Transactional
        public DocumentCategoryResponse toggleStatus(UUID id, EntityStatus status) {
                DocumentCategory category = documentCategoryRepository.findById(id)
                                .orElseThrow(() -> new NotFoundException("Không tìm thấy loại tài liệu với id: " + id));
                category.setStatus(status);
                DocumentCategory updated = documentCategoryRepository.save(category);
                return mapToResponse(updated);
        }

        @Override
        @Transactional(readOnly = true)
        public List<DocumentCategoryResponse> findAllForDropdown(String degreeLevel) {
                DegreeLevel degreeLevelEnum = null;
                if (degreeLevel != null && !degreeLevel.trim().isEmpty()) {
                        degreeLevelEnum = DegreeLevelUtils.stringToDegreeLevel(degreeLevel);
                }
                
                Pageable pageable = PageRequest.of(0, Integer.MAX_VALUE);
                Page<DocumentCategory> pageResult = documentCategoryRepository.searchCategories(
                                null, EntityStatus.ACTIVE, degreeLevelEnum, pageable);
                
                return pageResult.getContent().stream()
                                .map(this::mapToResponse)
                                .collect(Collectors.toList());
        }

        private DocumentCategoryResponse mapToResponse(DocumentCategory category) {
                List<String> roles = category.getRoles() != null
                                ? category.getRoles().stream()
                                                .map(DocumentCategoryRole::getRole)
                                                .collect(Collectors.toList())
                                : new ArrayList<>();

                return DocumentCategoryResponse.builder()
                                .id(category.getId())
                                .name(category.getName())
                                .description(category.getDescription())
                                .degreeLevel(category.getDegreeLevel() != null ? category.getDegreeLevel().name() : null)
                                .roles(roles)
                                .status(category.getStatus() != null ? category.getStatus().name().toLowerCase() : null)
                                .createdAt(category.getCreatedAt())
                                .build();
        }

        private void validateRoles(List<String> roles) {
                if (roles == null || roles.isEmpty()) {
                        return;
                }
                
                for (String role : roles) {
                        if (role == null || role.trim().isEmpty()) {
                                continue;
                        }
                        
                        String normalizedRole = role.trim().toUpperCase();
                        List<String> validRoles = List.of(
                                "STUDENT_MASTER", "STUDENT_DOCTORAL", "LECTURER_ADVISOR",
                                "POSTGRADUATE_STAFF", "DEPARTMENT_STAFF", "SUPER_ADMIN"
                        );
                        
                        if (!validRoles.contains(normalizedRole)) {
                                throw new IllegalArgumentException("Vai trò không hợp lệ: " + role);
                        }
                }
        }
}
