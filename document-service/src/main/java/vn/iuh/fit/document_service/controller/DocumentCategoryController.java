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
import vn.iuh.fit.document_service.dtos.document_category.request.DocumentCategoryCreateRequest;
import vn.iuh.fit.document_service.dtos.document_category.request.DocumentCategoryUpdateRequest;
import vn.iuh.fit.document_service.dtos.document_category.response.DocumentCategoryResponse;
import vn.iuh.fit.document_service.enums.EntityStatus;
import vn.iuh.fit.document_service.services.DocumentCategoryService;

@RestController
@RequestMapping("/api/v1/document-categories")
@RequiredArgsConstructor
public class DocumentCategoryController {

    private final DocumentCategoryService documentCategoryService;

    @PostMapping
    public ResponseEntity<DocumentCategoryResponse> create(@Valid @RequestBody DocumentCategoryCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(documentCategoryService.create(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<DocumentCategoryResponse> update(
            @PathVariable("id") UUID id,
            @Valid @RequestBody DocumentCategoryUpdateRequest request) {
        return ResponseEntity.ok(documentCategoryService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable("id") UUID id) {
        documentCategoryService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}")
    public ResponseEntity<DocumentCategoryResponse> findById(@PathVariable("id") UUID id) {
        return ResponseEntity.ok(documentCategoryService.findById(id));
    }

    @GetMapping
    public ResponseEntity<PaginationResponse<DocumentCategoryResponse>> findAll(
            @RequestParam(value = "keyword", required = false) String keyword,
            @RequestParam(value = "status", required = false) String status,
            @RequestParam(value = "degreeLevel", required = false) String degreeLevel,
            @RequestParam(value = "page", defaultValue = "1") int page,
            @RequestParam(value = "size", defaultValue = "10") int size) {
        EntityStatus entityStatus = null;
        if (status != null && !status.trim().isEmpty()) {
            try {
                entityStatus = EntityStatus.valueOf(status.toUpperCase());
            } catch (IllegalArgumentException e) {
            }
        }
        return ResponseEntity.ok(documentCategoryService.findAll(keyword, entityStatus, degreeLevel, page, size));
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<DocumentCategoryResponse> toggleStatus(
            @PathVariable("id") UUID id,
            @RequestParam("status") String status) {
        EntityStatus entityStatus = EntityStatus.valueOf(status.toUpperCase());
        return ResponseEntity.ok(documentCategoryService.toggleStatus(id, entityStatus));
    }

    @GetMapping("/dropdown")
    public ResponseEntity<List<DocumentCategoryResponse>> findAllForDropdown(
            @RequestParam(value = "degreeLevel", required = false) String degreeLevel) {
        return ResponseEntity.ok(documentCategoryService.findAllForDropdown(degreeLevel));
    }
}

