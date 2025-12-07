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

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import vn.iuh.fit.document_service.dtos.response.DocumentTemplateResponse;
import vn.iuh.fit.document_service.enums.TemplateType;
import vn.iuh.fit.document_service.services.DocumentTemplateService;

@RestController
@RequestMapping("/api/v1/document-templates")
@RequiredArgsConstructor
@Slf4j
public class DocumentTemplateController {

    private final DocumentTemplateService documentTemplateService;

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<DocumentTemplateResponse> create(
            @RequestPart("metadata") String metadataJson,
            @RequestPart(value = "file", required = false) MultipartFile file) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(documentTemplateService.create(metadataJson, file));
    }

    @PutMapping(value = "/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<DocumentTemplateResponse> update(
            @PathVariable("id") UUID id,
            @RequestPart("metadata") String metadataJson,
            @RequestPart(value = "file", required = false) MultipartFile file) {
        return ResponseEntity.ok(documentTemplateService.update(id, metadataJson, file));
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
            @RequestParam(value = "templateType", required = false) TemplateType templateType) {
        if (templateType == null) {
            return ResponseEntity.ok(documentTemplateService.findAll());
        }
        return ResponseEntity.ok(documentTemplateService.findByTemplateType(templateType));
    }

    @GetMapping("/by-type")
    public ResponseEntity<List<DocumentTemplateResponse>> findByTemplateType(
            @RequestParam("templateType") TemplateType templateType) {
        return ResponseEntity.ok(documentTemplateService.findByTemplateType(templateType));
    }

    @GetMapping("/{id}/download")
    public ResponseEntity<byte[]> download(@PathVariable("id") UUID id) {
        DocumentTemplateResponse template = documentTemplateService.findById(id);
        byte[] fileData = documentTemplateService.downloadFile(id);
        String contentType = documentTemplateService.getContentType(id);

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
        String contentType = documentTemplateService.getContentType(id);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "inline; filename=\"" + template.getFileName() + "\"")
                .contentType(MediaType.parseMediaType(contentType))
                .contentLength(fileData.length)
                .body(fileData);
    }
}

