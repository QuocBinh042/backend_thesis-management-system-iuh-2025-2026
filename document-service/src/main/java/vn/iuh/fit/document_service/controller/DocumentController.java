package vn.iuh.fit.document_service.controller;

import java.nio.charset.StandardCharsets;
import java.util.UUID;

import org.springframework.core.io.InputStreamResource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import vn.iuh.fit.document_service.dtos.document.response.DocumentCreateResponse;
import vn.iuh.fit.document_service.dtos.document.response.DocumentResponse;
import vn.iuh.fit.document_service.dtos.document.response.DownloadFileResponse;
import vn.iuh.fit.document_service.dtos.document.resquest.DocumentCreateRequest;
import vn.iuh.fit.document_service.dtos.document.resquest.DocumentMetadataRequest;
import vn.iuh.fit.document_service.dtos.document.resquest.DocumentRenameRequest;
import vn.iuh.fit.document_service.dtos.document.resquest.DocumentMoveRequest;
import vn.iuh.fit.document_service.services.DocumentService;
import vn.iuh.fit.document_service.security.RequestUserContext;

@RestController
@RequestMapping("/api/v1/documents")
@Slf4j
@RequiredArgsConstructor
public class DocumentController {
        private final DocumentService documentService;
        private final RequestUserContext userContext;

        @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
        public ResponseEntity<DocumentCreateResponse> createDocument(
                        @RequestPart("file") MultipartFile file,
                        @RequestPart("metadata") DocumentMetadataRequest metadata) {

                DocumentCreateRequest request = DocumentCreateRequest.builder()
                                .file(file)
                                .title(metadata.getTitle())
                                .description(metadata.getDescription())
                                .documentTypeId(metadata.getDocumentTypeId())
                                .folderId(metadata.getFolderId())
                                .isTemplate(metadata.getIsTemplate())
                                .build();
                request.setOwnerId(userContext.requireUserId());

                return ResponseEntity.ok(documentService.createDocument(request));
        }

        @GetMapping("/{documentId}/download")
        public ResponseEntity<InputStreamResource> downloadDocument(@PathVariable("documentId") UUID documentId) {
                DownloadFileResponse response = documentService.downloadDocument(documentId);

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

        @GetMapping("/folders/{folderId}/download")
        public ResponseEntity<InputStreamResource> downloadFolder(@PathVariable("folderId") UUID folderId) {
                DownloadFileResponse response = documentService.downloadFolder(folderId);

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

        @PatchMapping("/{documentId}/rename")
        public ResponseEntity<DocumentResponse> renameDocument(
                        @PathVariable("documentId") UUID documentId,
                        @Valid @RequestBody DocumentRenameRequest request) {
                DocumentResponse response = documentService.renameDocument(documentId, request.getNewName());
                return ResponseEntity.ok(response);
        }

        @PatchMapping("/{documentId}/move")
        public ResponseEntity<DocumentResponse> moveDocument(
                        @PathVariable("documentId") UUID documentId,
                        @RequestBody DocumentMoveRequest request) {
                UUID targetFolderId = request != null ? request.getTargetFolderId() : null;
                DocumentResponse response = documentService.moveDocument(documentId, targetFolderId);
                return ResponseEntity.ok(response);
        }

        @DeleteMapping("/{documentId}")
        public ResponseEntity<Void> moveDocumentToTrash(
                        @PathVariable("documentId") UUID documentId) {
                documentService.deleteDocument(documentId, userContext.requireUserId());
                return ResponseEntity.noContent().build();
        }

        @PostMapping("/{documentId}/restore")
        public ResponseEntity<DocumentResponse> restoreDocument(@PathVariable("documentId") UUID documentId) {
                DocumentResponse response = documentService.restoreDocument(documentId);
                return ResponseEntity.ok(response);
        }

        @DeleteMapping("/{documentId}/permanent")
        public ResponseEntity<Void> purgeDocument(@PathVariable("documentId") UUID documentId) {
                documentService.purgeDocument(documentId);
                return ResponseEntity.noContent().build();
        }
}
