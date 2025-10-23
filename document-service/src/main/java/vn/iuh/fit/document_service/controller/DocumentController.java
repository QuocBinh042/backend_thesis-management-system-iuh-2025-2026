package vn.iuh.fit.document_service.controller;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import vn.iuh.fit.document_service.dtos.document.response.DocumentCreateResponse;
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
}
