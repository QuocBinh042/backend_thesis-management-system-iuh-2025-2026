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
import vn.iuh.fit.document_service.dtos.response.StudentDocumentResponse;
import vn.iuh.fit.document_service.enums.DegreeLevel;
import vn.iuh.fit.document_service.enums.MasterTrack;
import vn.iuh.fit.document_service.enums.TemplateType;
import vn.iuh.fit.document_service.services.StudentDocumentService;

@RestController
@RequestMapping("/api/v1/student-documents")
@RequiredArgsConstructor
@Slf4j
public class StudentDocumentController {

    private final StudentDocumentService studentDocumentService;

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<StudentDocumentResponse> create(
            @RequestPart("metadata") String metadataJson,
            @RequestPart(value = "file", required = false) MultipartFile file) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(studentDocumentService.create(metadataJson, file));
    }

    @PutMapping(value = "/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<StudentDocumentResponse> update(
            @PathVariable("id") UUID id,
            @RequestPart("metadata") String metadataJson,
            @RequestPart(value = "file", required = false) MultipartFile file) {
        return ResponseEntity.ok(studentDocumentService.update(id, metadataJson, file));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable("id") UUID id) {
        studentDocumentService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}")
    public ResponseEntity<StudentDocumentResponse> findById(@PathVariable("id") UUID id) {
        return ResponseEntity.ok(studentDocumentService.findById(id));
    }

    @GetMapping
    public ResponseEntity<List<StudentDocumentResponse>> findAll(
            @RequestParam(value = "templateType", required = false) TemplateType templateType,
            @RequestParam(value = "degreeLevel", required = false) DegreeLevel degreeLevel,
            @RequestParam(value = "masterTrack", required = false) MasterTrack masterTrack) {
        if (templateType != null && degreeLevel != null) {
            return ResponseEntity.ok(studentDocumentService.findByTemplateTypeAndDegreeLevel(templateType, degreeLevel));
        }
        if (templateType != null) {
            return ResponseEntity.ok(studentDocumentService.findByTemplateType(templateType));
        }
        if (degreeLevel != null && masterTrack != null) {
            return ResponseEntity.ok(studentDocumentService.findByDegreeLevelAndMasterTrack(degreeLevel, masterTrack));
        }
        if (degreeLevel != null) {
            return ResponseEntity.ok(studentDocumentService.findByDegreeLevel(degreeLevel));
        }
        return ResponseEntity.ok(studentDocumentService.findAll());
    }

    @GetMapping("/{id}/download")
    public ResponseEntity<byte[]> download(@PathVariable("id") UUID id) {
        StudentDocumentResponse document = studentDocumentService.findById(id);
        byte[] fileData = studentDocumentService.downloadFile(id);
        String contentType = studentDocumentService.getContentType(id);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"" + document.getFileName() + "\"")
                .contentType(MediaType.parseMediaType(contentType))
                .contentLength(fileData.length)
                .body(fileData);
    }

    @GetMapping("/{id}/preview")
    public ResponseEntity<byte[]> preview(@PathVariable("id") UUID id) {
        StudentDocumentResponse document = studentDocumentService.findById(id);
        byte[] fileData = studentDocumentService.previewFile(id);
        String contentType = studentDocumentService.getContentType(id);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "inline; filename=\"" + document.getFileName() + "\"")
                .contentType(MediaType.parseMediaType(contentType))
                .contentLength(fileData.length)
                .body(fileData);
    }
}

