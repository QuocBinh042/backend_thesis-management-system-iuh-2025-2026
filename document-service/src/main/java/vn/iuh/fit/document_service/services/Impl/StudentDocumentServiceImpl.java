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
import vn.iuh.fit.document_service.repository.StudentDocumentCohortRepository;
import vn.iuh.fit.document_service.repository.StudentDocumentRepository;
import vn.iuh.fit.document_service.repository.StudentDocumentRoleRepository;
import vn.iuh.fit.document_service.services.StudentDocumentService;
import vn.iuh.fit.document_service.services.grpc.client.ThesisServiceGrpcClient;
import vn.iuh.fit.document_service.utils.DegreeLevelUtils;

@Service
@RequiredArgsConstructor
public class StudentDocumentServiceImpl implements StudentDocumentService {

    private final StudentDocumentRepository studentDocumentRepository;
    private final DocumentCategoryRepository documentCategoryRepository;
    private final StudentDocumentRoleRepository studentDocumentRoleRepository;
    private final StudentDocumentCohortRepository studentDocumentCohortRepository;
    private final ThesisServiceGrpcClient thesisServiceGrpcClient;

        @Override
        @Transactional
        public StudentDocumentResponse create(StudentDocumentCreateRequest request) {
                DocumentCategory category = documentCategoryRepository.findById(request.getCategoryId())
                                .orElseThrow(() -> new NotFoundException(
                                                "Không tìm thấy loại tài liệu với id: " + request.getCategoryId()));

                StudentDocument document = StudentDocument.builder()
                                .title(request.getTitle())
                                .description(request.getDescription())
                                .category(category)
                                .fileName(request.getFileName())
                                .fileUrl(request.getFileUrl())
                                .roles(new ArrayList<>())
                                .cohorts(new ArrayList<>())
                                .build();

                if (category.getRoles() != null && !category.getRoles().isEmpty()) {
                        List<StudentDocumentRole> roles = category.getRoles().stream()
                                        .map(catRole -> StudentDocumentRole.builder()
                                                        .studentDocument(document)
                                                        .role(catRole.getRole())
                                                        .build())
                                        .collect(Collectors.toList());
                        studentDocumentRoleRepository.saveAll(roles);
                        document.setRoles(roles);
                }

                StudentDocument saved = studentDocumentRepository.save(document);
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

                document.setTitle(request.getTitle());
                document.setDescription(request.getDescription());
                document.setCategory(category);
                document.setFileName(request.getFileName());
                document.setFileUrl(request.getFileUrl());

                studentDocumentRoleRepository.deleteByStudentDocumentId(id);
                document.getRoles().clear();

                if (category.getRoles() != null && !category.getRoles().isEmpty()) {
                        List<StudentDocumentRole> roles = category.getRoles().stream()
                                        .map(catRole -> StudentDocumentRole.builder()
                                                        .studentDocument(document)
                                                        .role(catRole.getRole())
                                                        .build())
                                        .collect(Collectors.toList());
                        studentDocumentRoleRepository.saveAll(roles);
                        document.setRoles(roles);
                }

                StudentDocument updated = studentDocumentRepository.save(document);
                return mapToResponse(updated);
        }

        @Override
        @Transactional
        public void delete(UUID id) {
                StudentDocument document = studentDocumentRepository.findById(id)
                                .orElseThrow(() -> new NotFoundException("Không tìm thấy tài liệu với id: " + id));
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
                
                DegreeLevel degreeLevelEnum = DegreeLevelUtils.stringToDegreeLevel(degreeLevel);
                String studentRole = DegreeLevelUtils.degreeLevelToStudentRole(degreeLevelEnum);
                
                String searchCohortId = cohortId;
                if (cohortId != null && !cohortId.trim().isEmpty()) {
                        var cohortResponse = thesisServiceGrpcClient.findCohortById(cohortId);
                        if (cohortResponse != null && cohortResponse.getName() != null && !cohortResponse.getName().isEmpty()) {
                                searchCohortId = cohortResponse.getName();
                        }
                }

                Page<StudentDocument> pageResult = studentDocumentRepository.searchDocuments(
                                searchKeyword, categoryId, status, studentRole, searchCohortId, pageable);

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
                                .fileName(original.getFileName())
                                .fileUrl(original.getFileUrl())
                                .roles(new ArrayList<>())
                                .cohorts(new ArrayList<>())
                                .build();

                if (original.getRoles() != null && !original.getRoles().isEmpty()) {
                        List<StudentDocumentRole> roles = original.getRoles().stream()
                                        .map(role -> StudentDocumentRole.builder()
                                                        .studentDocument(copy)
                                                        .role(role.getRole())
                                                        .build())
                                        .collect(Collectors.toList());
                        studentDocumentRoleRepository.saveAll(roles);
                        copy.setRoles(roles);
                }

                StudentDocument saved = studentDocumentRepository.save(copy);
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
                        List<String> validatedCohorts = new ArrayList<>();
                        for (String cohort : request.getCohorts()) {
                                if (cohort == null || cohort.trim().isEmpty()) {
                                        continue;
                                }
                                
                                String cohortId = cohort.trim();
                                var cohortResponse = thesisServiceGrpcClient.findCohortById(cohortId);
                                if (cohortResponse != null && cohortResponse.getId() != null && !cohortResponse.getId().isEmpty()) {
                                        validatedCohorts.add(cohortResponse.getName() != null && !cohortResponse.getName().isEmpty() 
                                                ? cohortResponse.getName() : cohortId);
                                } else {
                                        validatedCohorts.add(cohortId);
                                }
                        }
                        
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

                return StudentDocumentResponse.builder()
                                .id(document.getId())
                                .title(document.getTitle())
                                .description(document.getDescription())
                                .categoryId(document.getCategory().getId())
                                .categoryName(document.getCategory().getName())
                                .roles(roles)
                                .cohorts(cohorts)
                                .status(document.getStatus() != null ? document.getStatus().name().toLowerCase() : null)
                                .fileName(document.getFileName())
                                .fileUrl(document.getFileUrl())
                                .createdAt(document.getCreatedAt())
                                .build();
        }
}
