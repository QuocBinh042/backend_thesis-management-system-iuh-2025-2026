package vn.iuh.fit.document_service.controller;

import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.turkraft.springfilter.boot.Filter;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import vn.iuh.fit.document_service.dtos.PaginationResponse;
import vn.iuh.fit.document_service.dtos.document_type.request.DocumentTypeCreateRequest;
import vn.iuh.fit.document_service.dtos.document_type.response.DocumentTypeCreateResponse;
import vn.iuh.fit.document_service.dtos.document_type.response.DocumentTypeDropDownResponse;
import vn.iuh.fit.document_service.dtos.document_type.response.DocumentTypeResponse;
import vn.iuh.fit.document_service.entity.DocumentType;
import vn.iuh.fit.document_service.enums.DegreeLevel;
import vn.iuh.fit.document_service.services.DocumentTypeService;

@RestController
@RequestMapping("/api/v1/document-types")
@RequiredArgsConstructor
public class DocumentTypeController {
    private final DocumentTypeService documentTypeService;

    @PostMapping
    public ResponseEntity<DocumentTypeCreateResponse> createDocumentType(
            @Valid @RequestBody DocumentTypeCreateRequest request) {
        DocumentTypeCreateResponse response = documentTypeService.createDocumentType(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping()
    public ResponseEntity<?> getAllDocumentTypes(
            @Filter Specification<DocumentType> spec,
            @RequestParam(value = "degreeLevel", required = false) DegreeLevel degreeLevel,
            @RequestParam(value = "paged", required = false, defaultValue = "false") boolean paged,
            @PageableDefault(page = 0, size = 10) Pageable pageable) {
        if (paged) {
            Page<DocumentTypeResponse> page = documentTypeService.getAllDocumentTypesPaged(spec, pageable, degreeLevel);
            var response = PaginationResponse.<DocumentTypeResponse>builder()
                    .total(page.getTotalElements())
                    .page(page.getNumber())
                    .size(page.getSize())
                    .content(page.getContent())
                    .build();
            return ResponseEntity.ok(response);
        }

        List<DocumentTypeResponse> list = documentTypeService.getAllDocumentTypes(spec, degreeLevel);
        return ResponseEntity.ok(list);
    }

    @GetMapping("/{id}")
    public ResponseEntity<DocumentTypeResponse> getDocumentTypeById(@PathVariable("id") UUID id) {
        DocumentTypeResponse response = documentTypeService.getDocumentTypeById(id);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteDocumentTypeById(@PathVariable("id") UUID id) {
        documentTypeService.deleteDocumentTypeById(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/dropdown")
    public ResponseEntity<List<DocumentTypeDropDownResponse>> getDocumentTypesForDropdown(
            @RequestParam(value = "degreeLevel", required = false) DegreeLevel degreeLevel) {
        List<DocumentTypeDropDownResponse> response = documentTypeService.getDocumentTypesForDropdown(degreeLevel);
        return ResponseEntity.ok(response);
    }
}
