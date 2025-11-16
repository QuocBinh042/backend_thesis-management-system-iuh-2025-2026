package vn.iuh.fit.document_service.controller;

import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import vn.iuh.fit.document_service.dtos.PaginationResponse;
import vn.iuh.fit.document_service.dtos.student_document.request.StudentDocumentAssignCohortsRequest;
import vn.iuh.fit.document_service.dtos.student_document.request.StudentDocumentCreateRequest;
import vn.iuh.fit.document_service.dtos.student_document.request.StudentDocumentUpdateRequest;
import vn.iuh.fit.document_service.dtos.student_document.response.StudentDocumentResponse;
import vn.iuh.fit.document_service.enums.EntityStatus;
import vn.iuh.fit.document_service.services.StudentDocumentService;

@RestController
@RequestMapping("/api/v1/student-documents")
@RequiredArgsConstructor
public class StudentDocumentController {

    private final StudentDocumentService studentDocumentService;

    @PostMapping
    public ResponseEntity<StudentDocumentResponse> create(@Valid @RequestBody StudentDocumentCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(studentDocumentService.create(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<StudentDocumentResponse> update(
            @PathVariable UUID id,
            @Valid @RequestBody StudentDocumentUpdateRequest request) {
        return ResponseEntity.ok(studentDocumentService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        studentDocumentService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}")
    public ResponseEntity<StudentDocumentResponse> findById(@PathVariable UUID id) {
        return ResponseEntity.ok(studentDocumentService.findById(id));
    }

    @GetMapping
    public ResponseEntity<PaginationResponse<StudentDocumentResponse>> findAll(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) UUID categoryId,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String degreeLevel,
            @RequestParam(required = false) String cohortId,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        EntityStatus entityStatus = null;
        if (status != null && !status.trim().isEmpty()) {
            try {
                entityStatus = EntityStatus.valueOf(status.toUpperCase());
            } catch (IllegalArgumentException e) {
            }
        }
        return ResponseEntity.ok(studentDocumentService.findAll(keyword, categoryId, entityStatus, degreeLevel, cohortId, page, size));
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<StudentDocumentResponse> toggleStatus(
            @PathVariable UUID id,
            @RequestParam String status) {
        EntityStatus entityStatus = EntityStatus.valueOf(status.toUpperCase());
        return ResponseEntity.ok(studentDocumentService.toggleStatus(id, entityStatus));
    }

    @PostMapping("/{id}/copy")
    public ResponseEntity<StudentDocumentResponse> copy(@PathVariable UUID id) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(studentDocumentService.copy(id));
    }

    @PutMapping("/{id}/cohorts")
    public ResponseEntity<StudentDocumentResponse> assignCohorts(
            @PathVariable UUID id,
            @Valid @RequestBody StudentDocumentAssignCohortsRequest request) {
        return ResponseEntity.ok(studentDocumentService.assignCohorts(id, request));
    }

    @GetMapping("/category/{categoryId}")
    public ResponseEntity<List<StudentDocumentResponse>> findAllByCategoryId(@PathVariable UUID categoryId) {
        return ResponseEntity.ok(studentDocumentService.findAllByCategoryId(categoryId));
    }
}

