package vn.iuh.fit.document_service.services.Impl;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import vn.iuh.fit.document_service.dtos.request.StudentSubmissionDocumentCreateRequest;
import vn.iuh.fit.document_service.dtos.response.StudentSubmissionDocumentResponse;
import vn.iuh.fit.document_service.entity.StudentSubmissionDocument;
import vn.iuh.fit.document_service.exceptions.NotFoundException;
import vn.iuh.fit.document_service.repository.StudentSubmissionDocumentRepository;
import vn.iuh.fit.document_service.services.StudentSubmissionDocumentService;

@Service
@RequiredArgsConstructor
@Log4j2
public class StudentSubmissionDocumentServiceImpl implements StudentSubmissionDocumentService {

    private final StudentSubmissionDocumentRepository repository;

    @Override
    @Transactional
    public StudentSubmissionDocumentResponse create(StudentSubmissionDocumentCreateRequest request) {
        log.info("[CREATE] title={}, createdBy={}", request.getTitle(), request.getCreatedBy());
        StudentSubmissionDocument document = StudentSubmissionDocument.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                .createdBy(request.getCreatedBy())
                .build();

        StudentSubmissionDocument saved = repository.save(document);
        StudentSubmissionDocumentResponse response = mapToResponse(saved);
        log.info("[CREATE] success id={}", response.getId());
        return response;
    }

    @Override
    @Transactional(readOnly = true)
    public StudentSubmissionDocumentResponse findById(UUID id) {
        log.info("[FIND-BY-ID] id={}", id);
        StudentSubmissionDocument document = repository.findById(id)
                .orElseThrow(() -> {
                    log.error("[FIND-BY-ID] not_found id={}", id);
                    return new NotFoundException("Không tìm thấy hồ sơ với id: " + id);
                });
        StudentSubmissionDocumentResponse response = mapToResponse(document);
        log.info("[FIND-BY-ID] success id={}", id);
        return response;
    }

    @Override
    @Transactional(readOnly = true)
    public List<StudentSubmissionDocumentResponse> findByCreatedBy(String createdBy) {
        log.info("[FIND-BY-CREATED-BY] createdBy={}", createdBy);
        List<StudentSubmissionDocument> documents = repository.findByCreatedBy(createdBy);
        List<StudentSubmissionDocumentResponse> responses = documents.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
        log.info("[FIND-BY-CREATED-BY] success createdBy={}, count={}", createdBy, responses.size());
        return responses;
    }

    @Override
    @Transactional(readOnly = true)
    public List<StudentSubmissionDocumentResponse> findByIds(List<UUID> ids) {
        log.info("[FIND-BY-IDS] idsCount={}", ids != null ? ids.size() : 0);
        List<StudentSubmissionDocument> documents = repository.findByIdIn(ids);
        List<StudentSubmissionDocumentResponse> responses = documents.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
        log.info("[FIND-BY-IDS] success idsCount={}, foundCount={}", ids != null ? ids.size() : 0, responses.size());
        return responses;
    }

    private StudentSubmissionDocumentResponse mapToResponse(StudentSubmissionDocument document) {
        return StudentSubmissionDocumentResponse.builder()
                .id(document.getId())
                .title(document.getTitle())
                .description(document.getDescription())
                .fileName(document.getFileName())
                .fileUrl(document.getFileUrl())
                .fileId(null)
                .createdBy(document.getCreatedBy())
                .createdAt(document.getCreatedAt())
                .build();
    }
}

