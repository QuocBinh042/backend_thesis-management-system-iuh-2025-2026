package vn.iuh.fit.document_service.controller;

import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.fasterxml.jackson.databind.ObjectMapper;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import vn.iuh.fit.document_service.dtos.document_template.request.DocumentTemplateCreateRequest;
import vn.iuh.fit.document_service.dtos.document_template.request.DocumentTemplateUpdateRequest;
import vn.iuh.fit.document_service.dtos.document_template.response.DocumentTemplateResponse;
import vn.iuh.fit.document_service.enums.CommitteeType;
import vn.iuh.fit.document_service.enums.DegreeLevel;
import vn.iuh.fit.document_service.enums.TemplateType;
import vn.iuh.fit.document_service.services.DocumentTemplateService;

@RestController
@RequestMapping("/api/v1/document-templates")
@RequiredArgsConstructor
@Slf4j
public class DocumentTemplateController {

    private final DocumentTemplateService documentTemplateService;
    private final ObjectMapper objectMapper;

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<DocumentTemplateResponse> create(
            @RequestPart("metadata") String metadataJson,
            @RequestPart(value = "file", required = false) MultipartFile file) {
        try {
            DocumentTemplateCreateRequest request = objectMapper.readValue(metadataJson, DocumentTemplateCreateRequest.class);
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(documentTemplateService.create(request, file));
        } catch (Exception e) {
            log.error("Error creating document template: {}", e.getMessage());
            throw new RuntimeException("Không thể tạo template", e);
        }
    }

    @PutMapping(value = "/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<DocumentTemplateResponse> update(
            @PathVariable("id") UUID id,
            @RequestPart("metadata") String metadataJson,
            @RequestPart(value = "file", required = false) MultipartFile file) {
        try {
            DocumentTemplateUpdateRequest request = objectMapper.readValue(metadataJson, DocumentTemplateUpdateRequest.class);
            return ResponseEntity.ok(documentTemplateService.update(id, request, file));
        } catch (Exception e) {
            log.error("Error updating document template: {}", e.getMessage());
            throw new RuntimeException("Không thể cập nhật template", e);
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable("id") UUID id) {
        documentTemplateService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}")
    public ResponseEntity<DocumentTemplateResponse> findById(@PathVariable("id") UUID id) {
        return ResponseEntity.ok(documentTemplateService.findById(id));
    }

    @GetMapping
    public ResponseEntity<List<DocumentTemplateResponse>> findAll(
            @RequestParam(value = "templateType", required = false) TemplateType templateType,
            @RequestParam(value = "committeeType", required = false) CommitteeType committeeType,
            @RequestParam(value = "degreeLevel", required = false) DegreeLevel degreeLevel) {
        if (templateType == null && committeeType == null && degreeLevel == null) {
            return ResponseEntity.ok(documentTemplateService.findAll());
        }
        return ResponseEntity.ok(documentTemplateService.findByFilters(templateType, committeeType, degreeLevel));
    }

    @GetMapping("/by-type")
    public ResponseEntity<List<DocumentTemplateResponse>> findByTemplateType(
            @RequestParam("templateType") TemplateType templateType) {
        return ResponseEntity.ok(documentTemplateService.findByTemplateType(templateType));
    }

    @GetMapping("/by-committee-type")
    public ResponseEntity<DocumentTemplateResponse> findByCommitteeType(
            @RequestParam("committeeType") CommitteeType committeeType,
            @RequestParam(value = "degreeLevel", required = false) DegreeLevel degreeLevel) {
        DocumentTemplateResponse response;
        if (degreeLevel != null) {
            response = documentTemplateService.findByCommitteeTypeAndDegreeLevel(committeeType, degreeLevel);
        } else {
            response = documentTemplateService.findByCommitteeType(committeeType);
        }
        if (response == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(response);
    }

    @GetMapping("/by-template-type")
    public ResponseEntity<DocumentTemplateResponse> findByTemplateTypeAndDegreeLevel(
            @RequestParam("templateType") TemplateType templateType,
            @RequestParam(value = "degreeLevel", required = false) DegreeLevel degreeLevel) {
        DocumentTemplateResponse response = documentTemplateService.findByTemplateTypeAndDegreeLevel(templateType, degreeLevel);
        if (response == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}/download")
    public ResponseEntity<byte[]> download(@PathVariable("id") UUID id) {
        DocumentTemplateResponse template = documentTemplateService.findById(id);
        byte[] fileData = documentTemplateService.downloadFile(id);

        String contentType = template.getContentType() != null 
                ? template.getContentType() 
                : "application/vnd.openxmlformats-officedocument.wordprocessingml.document";

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"" + template.getFileName() + "\"")
                .contentType(MediaType.parseMediaType(contentType))
                .contentLength(fileData.length)
                .body(fileData);
    }

    @GetMapping("/{id}/preview")
    public ResponseEntity<byte[]> preview(@PathVariable("id") UUID id) {
        DocumentTemplateResponse template = documentTemplateService.findById(id);
        byte[] fileData = documentTemplateService.previewFile(id);

        String contentType = template.getContentType() != null 
                ? template.getContentType() 
                : "application/vnd.openxmlformats-officedocument.wordprocessingml.document";

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "inline; filename=\"" + template.getFileName() + "\"")
                .contentType(MediaType.parseMediaType(contentType))
                .contentLength(fileData.length)
                .body(fileData);
    }
}

