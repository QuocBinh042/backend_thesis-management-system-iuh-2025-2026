package vn.iuh.fit.document_service.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import vn.iuh.fit.document_service.dtos.attachment.AttachmentUploadRequest;
import vn.iuh.fit.document_service.dtos.attachment.AttachmentUploadResponse;
import vn.iuh.fit.document_service.services.AttachmentFileService;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/attachments")
@RequiredArgsConstructor
@Slf4j
public class AttachmentController {

    private final AttachmentFileService attachmentFileService;

    @PostMapping(value = "/upload", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<AttachmentUploadResponse>> uploadAttachments(
            @Valid @RequestBody List<AttachmentUploadRequest> requests) {
        List<AttachmentUploadResponse> responses = attachmentFileService.uploadAttachments(requests);
        return ResponseEntity.status(HttpStatus.CREATED).body(responses);
    }

    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<List<AttachmentUploadResponse>> uploadMultipart(
            @RequestPart(name = "files", required = false) List<MultipartFile> files) {
        List<MultipartFile> safeFiles = files != null ? files : List.of();
        List<AttachmentUploadRequest> requests = safeFiles.stream()
                .filter(file -> file != null && !file.isEmpty())
                .map(file -> {
                    try {
                        return AttachmentUploadRequest.builder()
                                .filename(file.getOriginalFilename())
                                .mimeType(file.getContentType())
                                .data(file.getBytes())
                                .build();
                    } catch (Exception ex) {
                        throw new RuntimeException("Unable to read attachment content", ex);
                    }
                })
                .toList();
        List<AttachmentUploadResponse> responses = attachmentFileService.uploadAttachments(requests);
        return ResponseEntity.status(HttpStatus.CREATED).body(responses);
    }

    @GetMapping("/{id}")
    public ResponseEntity<AttachmentUploadResponse> getMetadata(@PathVariable UUID id) {
        return ResponseEntity.ok(attachmentFileService.findById(id));
    }

    @GetMapping("/{id}/download")
    public ResponseEntity<InputStreamResource> download(@PathVariable UUID id) {
        AttachmentFileService.AttachmentDownloadResult downloadResult = attachmentFileService.download(id);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"" + downloadResult.metadata().getFilename() + "\"")
                .contentType(resolveMediaType(downloadResult.metadata().getMimeType()))
                .contentLength(downloadResult.metadata().getFileSize())
                .body(downloadResult.resource());
    }

    @GetMapping("/{id}/preview")
    public ResponseEntity<InputStreamResource> preview(@PathVariable UUID id) {
        AttachmentFileService.AttachmentDownloadResult downloadResult = attachmentFileService.download(id);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "inline; filename=\"" + downloadResult.metadata().getFilename() + "\"")
                .contentType(resolveMediaType(downloadResult.metadata().getMimeType()))
                .contentLength(downloadResult.metadata().getFileSize())
                .body(downloadResult.resource());
    }

    private MediaType resolveMediaType(String mimeType) {
        try {
            return MediaType.parseMediaType(mimeType);
        } catch (Exception ex) {
            log.warn("Unknown mime type {}, fallback to application/octet-stream", mimeType);
            return MediaType.APPLICATION_OCTET_STREAM;
        }
    }
}
