package vn.iuh.fit.document_service.services.Impl;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import vn.iuh.fit.document_service.dtos.student_submission_document.request.StudentSubmissionDocumentCreateRequest;
import vn.iuh.fit.document_service.dtos.student_submission_document.response.StudentSubmissionDocumentResponse;
import vn.iuh.fit.document_service.entity.StudentSubmissionDocument;
import vn.iuh.fit.document_service.exceptions.NotFoundException;
import vn.iuh.fit.document_service.repository.StudentSubmissionDocumentRepository;
import vn.iuh.fit.document_service.services.StudentSubmissionDocumentService;

@Service
@RequiredArgsConstructor
@Slf4j
public class StudentSubmissionDocumentServiceImpl implements StudentSubmissionDocumentService {

    private final StudentSubmissionDocumentRepository repository;

    @Override
    @Transactional
    public StudentSubmissionDocumentResponse create(StudentSubmissionDocumentCreateRequest request) {
        StudentSubmissionDocument document = StudentSubmissionDocument.builder()
                .title(request.getTitle())
                .studentId(request.getStudentId())
                .build();

        StudentSubmissionDocument saved = repository.save(document);
        return mapToResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public StudentSubmissionDocumentResponse findById(UUID id) {
        StudentSubmissionDocument document = repository.findById(id)
                .orElseThrow(() -> new NotFoundException("Không tìm thấy hồ sơ với id: " + id));
        return mapToResponse(document);
    }

    @Override
    @Transactional(readOnly = true)
    public List<StudentSubmissionDocumentResponse> findByStudentId(String studentId) {
        List<StudentSubmissionDocument> documents = repository.findByStudentId(studentId);
        return documents.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<StudentSubmissionDocumentResponse> findByIds(List<UUID> ids) {
        List<StudentSubmissionDocument> documents = repository.findByIdIn(ids);
        return documents.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    private StudentSubmissionDocumentResponse mapToResponse(StudentSubmissionDocument document) {
        return StudentSubmissionDocumentResponse.builder()
                .id(document.getId())
                .title(document.getTitle())
                .fileName(document.getFileName())
                .fileUrl(document.getFileUrl())
                .fileId(null) // Có thể thêm sau nếu cần
                .studentId(document.getStudentId())
                .status(null) // Không có status vì không extend AuditableEntity
                .createdAt(null) // Không có createdAt vì không extend AuditableEntity
                .build();
    }
}

