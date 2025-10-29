package vn.iuh.fit.document_service.services.Impl;

import java.io.IOException;
import java.io.InputStream;
import java.time.Instant;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import vn.iuh.fit.document_service.dtos.document.response.DocumentCreateResponse;
import vn.iuh.fit.document_service.dtos.document.response.DownloadFileResponse;
import vn.iuh.fit.document_service.dtos.document.resquest.DocumentCreateRequest;
import vn.iuh.fit.document_service.entity.Document;
import vn.iuh.fit.document_service.entity.DocumentType;
import vn.iuh.fit.document_service.entity.DocumentVersion;
import vn.iuh.fit.document_service.entity.Folder;
import vn.iuh.fit.document_service.enums.LifecycleState;
import vn.iuh.fit.document_service.enums.VirusScanStatus;
import vn.iuh.fit.document_service.repository.DocumentRepository;
import vn.iuh.fit.document_service.repository.DocumentTypeRepository;
import vn.iuh.fit.document_service.repository.DocumentVersionRepository;
import vn.iuh.fit.document_service.repository.FolderRepository;
import vn.iuh.fit.document_service.repository.ObjectRepository;
import vn.iuh.fit.document_service.services.DocumentService;
import vn.iuh.fit.document_service.utils.StorageService;

@Service
@RequiredArgsConstructor
@Slf4j
public class DocumentServiceImpl implements DocumentService {
        private final ObjectRepository objectRepository;
        private final DocumentRepository documentRepository;
        private final DocumentVersionRepository documentVersionRepository;
        private final DocumentTypeRepository documentTypeRepository;
        private final FolderRepository folderRepository;
        private final StorageService storageService;

        @Override
        @Transactional
        public DocumentCreateResponse createDocument(DocumentCreateRequest request) {
                MultipartFile file = request.getFile();

                try {
                        String objectKey = String.format("%tY/%<tm/%<td/%s_%s",
                                        java.util.Date.from(Instant.now()),
                                        UUID.randomUUID(),
                                        file.getOriginalFilename());

                        storageService.uploadFile("documents", objectKey, file.getInputStream(), file.getContentType(),
                                        file.getSize());

                        vn.iuh.fit.document_service.entity.Object object = vn.iuh.fit.document_service.entity.Object
                                        .builder()
                                        .minioBucket("documents")
                                        .minioObjectKey(objectKey)
                                        .objectHash(UUID.randomUUID().toString())
                                        .sizeBytes(file.getSize())
                                        .refCount(1)
                                        .build();
                        objectRepository.save(object);

                        DocumentType documentType = documentTypeRepository.findById(request.getDocumentTypeId())
                                        .orElseThrow(() -> new RuntimeException("DocumentType not found"));
                        Folder folder = null;
                        if (request.getFolderId() != null) {
                                folder = folderRepository.findById(request.getFolderId())
                                                .orElseThrow(() -> new RuntimeException("Folder not found"));
                                folder.setDocCount(folder.getDocCount() + 1);
                                folder.setSize(folder.getSize() + file.getSize());
                                folderRepository.save(folder);
                        }

                        Document document = Document.builder()
                                        .externalId(UUID.randomUUID().toString())
                                        .title(request.getTitle())
                                        .description(request.getDescription())
                                        .ownerId(request.getOwnerId())
                                        .documentType(documentType)
                                        .folder(folder)
                                        .visibility(vn.iuh.fit.document_service.enums.VisibilityType.PRIVATE)
                                        .build();
                        documentRepository.save(document);

                        DocumentVersion version = DocumentVersion.builder()
                                        .versionNo(1)
                                        .fileName(file.getOriginalFilename())
                                        .uploadedBy(request.getOwnerId())
                                        .uploadedAt(Instant.now())
                                        .mimeType(file.getContentType())
                                        .sizeBytes(file.getSize())
                                        .object(object)
                                        .document(document)
                                        .virusScanStatus(VirusScanStatus.CLEAN)
                                        .lifecycle(LifecycleState.CURRENT)
                                        .build();
                        documentVersionRepository.save(version);

                        document.setCurrentVersion(version);
                        documentRepository.save(document);

                        log.info("Created document '{}' with version 1", document.getTitle());

                        return DocumentCreateResponse.builder()
                                        .id(document.getId())
                                        .externalId(document.getExternalId())
                                        .title(document.getTitle())
                                        .description(document.getDescription())
                                        .ownerId(document.getOwnerId())
                                        .folder(folder != null ? DocumentCreateResponse.FolderResponse.builder()
                                                        .id(folder.getId())
                                                        .name(folder.getName())
                                                        .ownerId(folder.getOwnerId())
                                                        .visibility(folder.getVisibility())
                                                        .build()
                                                        : null)
                                        .documentTypeName(documentType.getName())
                                        .versionNo(version.getVersionNo())
                                        .fileName(version.getFileName())
                                        .mimeType(version.getMimeType())
                                        .sizeBytes(version.getSizeBytes())
                                        .uploadedAt(version.getUploadedAt())
                                        .visibility(document.getVisibility())
                                        .build();

                } catch (IOException e) {
                        throw new RuntimeException("Failed to upload file: " + e.getMessage(), e);
                }
        }

        @Override
        public DownloadFileResponse downloadDocument(UUID versionId) {
                DocumentVersion version = documentVersionRepository.findById(versionId)
                                .orElseThrow(() -> new RuntimeException(
                                                "DocumentVersion not found with id: " + versionId));

                vn.iuh.fit.document_service.entity.Object storageObject = version.getObject();

                if (storageObject == null) {
                        throw new RuntimeException("Storage object not found for version: " + versionId);
                }

                log.info("Downloading document version '{}' using storage object key '{}'",
                                versionId, storageObject.getMinioObjectKey());

                InputStream inputStream = storageService.downloadFile(
                                "documents",
                                storageObject.getMinioObjectKey());

                return new DownloadFileResponse(
                                inputStream,
                                version.getFileName(),
                                version.getMimeType(),
                                version.getSizeBytes());
        }
}
