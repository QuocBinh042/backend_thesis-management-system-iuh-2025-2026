package vn.iuh.fit.document_service.controller;

import java.nio.charset.StandardCharsets;
import java.util.UUID;

import org.springframework.core.io.InputStreamResource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import vn.iuh.fit.document_service.dtos.document.response.DocumentCreateResponse;
import vn.iuh.fit.document_service.dtos.document.response.DownloadFileResponse;
import vn.iuh.fit.document_service.dtos.document.resquest.DocumentCreateRequest;
import vn.iuh.fit.document_service.dtos.document.resquest.DocumentMetadataRequest;
import vn.iuh.fit.document_service.services.DocumentService;

@RestController
@RequestMapping("/api/v1/documents")
@Slf4j
@RequiredArgsConstructor
public class DocumentController {
    private final DocumentService documentService;

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<DocumentCreateResponse> createDocument(
            @RequestPart("file") MultipartFile file,
            @RequestPart("metadata") DocumentMetadataRequest metadata) {

        DocumentCreateRequest request = DocumentCreateRequest.builder()
                .file(file)
                .title(metadata.getTitle())
                .description(metadata.getDescription())
                .ownerId(metadata.getOwnerId())
                .documentTypeId(metadata.getDocumentTypeId())
                .folderId(metadata.getFolderId())
                .build();

        return ResponseEntity.ok(documentService.createDocument(request));
    }

    @GetMapping("/versions/{versionId}/download")
    public ResponseEntity<InputStreamResource> downloadDocument(@PathVariable("versionId") UUID versionId) {
        DownloadFileResponse response = documentService.downloadDocument(versionId);

        InputStreamResource resource = new InputStreamResource(response.inputStream());

        ContentDisposition contentDisposition = ContentDisposition.builder("attachment")
                .filename(response.fileName(), StandardCharsets.UTF_8)
                .build();

        HttpHeaders headers = new HttpHeaders();
        headers.setContentDisposition(contentDisposition);
        headers.setContentType(MediaType.parseMediaType(response.mimeType()));
        headers.setContentLength(response.sizeBytes());

        return ResponseEntity.ok()
                .headers(headers)
                .body(resource);
    }
}
