package vn.iuh.fit.document_service.services.Impl;

import java.io.FilterInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import vn.iuh.fit.document_service.dtos.document.response.DocumentCreateResponse;
import vn.iuh.fit.document_service.dtos.document.response.DocumentResponse;
import vn.iuh.fit.document_service.dtos.document.response.DownloadFileResponse;
import vn.iuh.fit.document_service.dtos.document.resquest.DocumentCreateRequest;
import vn.iuh.fit.document_service.entity.AuditableEntity;
import vn.iuh.fit.document_service.entity.Document;
import vn.iuh.fit.document_service.entity.DocumentType;
import vn.iuh.fit.document_service.entity.DocumentVersion;
import vn.iuh.fit.document_service.entity.Folder;
import vn.iuh.fit.document_service.entity.FolderHierarchy;
import vn.iuh.fit.document_service.enums.LifecycleState;
import vn.iuh.fit.document_service.enums.VirusScanStatus;
import vn.iuh.fit.document_service.repository.DocumentRepository;
import vn.iuh.fit.document_service.repository.DocumentTypeRepository;
import vn.iuh.fit.document_service.repository.DocumentVersionRepository;
import vn.iuh.fit.document_service.repository.FolderHierarchyRepository;
import vn.iuh.fit.document_service.repository.FolderRepository;
import vn.iuh.fit.document_service.repository.ObjectRepository;
import vn.iuh.fit.document_service.services.DocumentService;
import vn.iuh.fit.document_service.utils.StorageService;
import vn.iuh.fit.document_service.security.RequestUserContext;
import vn.iuh.fit.document_service.security.AccessControlService;

@Service
@RequiredArgsConstructor
@Slf4j
public class DocumentServiceImpl implements DocumentService {
        private final ObjectRepository objectRepository;
        private final DocumentRepository documentRepository;
        private final DocumentVersionRepository documentVersionRepository;
        private final DocumentTypeRepository documentTypeRepository;
        private final FolderRepository folderRepository;
        private final FolderHierarchyRepository folderHierarchyRepository;
        private final StorageService storageService;
        private final RequestUserContext userContext;
        private final AccessControlService accessControlService;

        @Override
        @Transactional
        public DocumentCreateResponse createDocument(DocumentCreateRequest request) {
                MultipartFile file = request.getFile();
                String currentUserId = userContext.requireUserId();
                request.setOwnerId(currentUserId);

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
                                accessControlService.assertCanModifyFolder(folder, currentUserId);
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
                                        .isTemplate(request.getIsTemplate())
                                        .visibility(vn.iuh.fit.document_service.enums.VisibilityType.PRIVATE)
                                        .build();
                        documentRepository.save(document);

                        DocumentVersion version = DocumentVersion.builder()
                                        .versionNo(1)
                                        .fileName(file.getOriginalFilename())
                                        .uploadedBy(currentUserId)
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
        public DownloadFileResponse downloadDocument(UUID documentId) {
                Document document = documentRepository.findById(documentId)
                                .orElseThrow(() -> new RuntimeException(
                                                "Document not found with id: " + documentId));
                String userId = userContext.requireUserId();
                accessControlService.assertCanViewDocument(document, userId);
                ensureNotDeleted(document, "Document is deleted and cannot be downloaded");
                if (document.getFolder() != null && document.getFolder().isDeleted()) {
                        throw new IllegalStateException(
                                        "Document is located in a folder that is currently in the trash.");
                }
                log.info("Found document '{}' for download", document.getTitle());

                DocumentVersion version = document.getCurrentVersion();

                if (version == null) {
                        throw new RuntimeException("No current version found for document: " + documentId);
                }

                vn.iuh.fit.document_service.entity.Object storageObject = version.getObject();

                if (storageObject == null) {
                        throw new RuntimeException("Storage object not found for document: " + documentId);
                }

                log.info("Downloading document '{}' using storage object key '{}'",
                                documentId, storageObject.getMinioObjectKey());

                InputStream inputStream = storageService.downloadFile(
                                "documents",
                                storageObject.getMinioObjectKey());

                return new DownloadFileResponse(
                                inputStream,
                                version.getFileName(),
                                version.getMimeType(),
                                version.getSizeBytes());
        }

        @Override
        @Transactional
        public DownloadFileResponse downloadFolder(UUID folderId) {
                Folder rootFolder = folderRepository.findById(folderId)
                                .orElseThrow(() -> new RuntimeException("Folder not found with id: " + folderId));
                String userId = userContext.requireUserId();
                accessControlService.assertCanViewFolder(rootFolder, userId);
                ensureNotDeleted(rootFolder, "Folder is deleted and cannot be downloaded");

                Set<UUID> folderIds = new LinkedHashSet<>();
                folderIds.add(folderId);

                List<FolderHierarchy> descendants = folderHierarchyRepository.findByAncestor_Id(folderId);
                for (FolderHierarchy relation : descendants) {
                        folderIds.add(relation.getDescendant().getId());
                }

                Map<UUID, Folder> foldersById = new HashMap<>();
                for (Folder folder : folderRepository.findAllById(folderIds)) {
                        foldersById.put(folder.getId(), folder);
                }

                Folder resolvedRoot = foldersById.getOrDefault(folderId, rootFolder);

                Map<UUID, String> pathCache = new HashMap<>();
                pathCache.put(folderId, resolvedRoot.getName());

                List<Document> documents = new ArrayList<>();
                for (UUID currentFolderId : folderIds) {
                        documents.addAll(
                                        documentRepository
                                                        .findAllWithCurrentVersionAndObjectByFolderId(currentFolderId)
                                                        .stream()
                                                        .filter(doc -> accessControlService.canViewDocument(doc, userId))
                                                        .toList());
                }

                Set<String> directoryEntries = new LinkedHashSet<>();
                directoryEntries.add(resolvedRoot.getName() + "/");

                for (UUID currentFolderId : folderIds) {
                        if (currentFolderId.equals(folderId)) {
                                continue;
                        }
                        Folder folder = foldersById.get(currentFolderId);
                        if (folder == null || folder.isDeleted() || !accessControlService.canViewFolder(folder, userId)) {
                                continue;
                        }
                        String folderPath = resolveRelativePath(folder, folderId, foldersById, pathCache);
                        directoryEntries.add(folderPath + "/");
                }

                Set<String> usedFileEntries = new HashSet<>();
                Path tempZip;
                try {
                        tempZip = Files.createTempFile("folder-download-", ".zip");
                } catch (IOException e) {
                        throw new RuntimeException("Failed to create temporary file for folder zip: " + e.getMessage(),
                                        e);
                }

                try (ZipOutputStream zipOutputStream = new ZipOutputStream(Files.newOutputStream(tempZip))) {
                        for (String directory : directoryEntries) {
                                ZipEntry dirEntry = new ZipEntry(directory);
                                zipOutputStream.putNextEntry(dirEntry);
                                zipOutputStream.closeEntry();
                        }

                        for (Document document : documents) {
                                if (document.isDeleted()) {
                                        continue;
                                }
                                DocumentVersion version = document.getCurrentVersion();
                                if (version == null) {
                                        log.warn("Skipping document {} because it has no current version",
                                                        document.getId());
                                        continue;
                                }

                                vn.iuh.fit.document_service.entity.Object storageObject = version.getObject();
                                if (storageObject == null) {
                                        log.warn("Skipping document {} due to missing storage object",
                                                        document.getId());
                                        continue;
                                }

                                Folder documentFolder = document.getFolder();
                                if (documentFolder != null
                                                && !accessControlService.canViewFolder(documentFolder, userId)) {
                                        continue;
                                }
                                String basePath = documentFolder != null
                                                ? resolveRelativePath(documentFolder, folderId, foldersById, pathCache)
                                                : resolvedRoot.getName();

                                String entryName = generateUniqueEntryName(basePath, version.getFileName(),
                                                usedFileEntries);

                                storageService.writeObjectToZip(
                                                storageObject.getMinioBucket(),
                                                storageObject.getMinioObjectKey(),
                                                zipOutputStream,
                                                entryName);
                        }
                } catch (IOException e) {
                        try {
                                Files.deleteIfExists(tempZip);
                        } catch (IOException ex) {
                                log.warn("Failed to delete temporary zip file after error", ex);
                        }
                        throw new RuntimeException("Failed to assemble folder zip: " + e.getMessage(), e);
                }

                try {
                        long sizeBytes = Files.size(tempZip);
                        InputStream inputStream = new DeleteOnCloseFileInputStream(tempZip);
                        String zipFileName = resolvedRoot.getName() + ".zip";
                        return new DownloadFileResponse(inputStream, zipFileName, "application/zip", sizeBytes);
                } catch (IOException e) {
                        try {
                                Files.deleteIfExists(tempZip);
                        } catch (IOException ex) {
                                log.warn("Failed to delete temporary zip file after size retrieval error", ex);
                        }
                        throw new RuntimeException("Failed to prepare folder zip for download: " + e.getMessage(), e);
                }
        }

        @Override
        @Transactional
        public void deleteDocument(UUID documentId, String actorId) {
                String currentUserId = userContext.requireUserId();
                Document document = documentRepository.findById(documentId)
                                .orElseThrow(() -> new RuntimeException("Document not found with id: " + documentId));
                accessControlService.assertCanManageDocument(document, currentUserId);
                deleteDocumentInternal(document, currentUserId, true);
        }

        @Override
        @Transactional
        public DocumentResponse restoreDocument(UUID documentId) {
                Document document = documentRepository.findById(documentId)
                                .orElseThrow(() -> new RuntimeException("Document not found with id: " + documentId));
                String userId = userContext.requireUserId();
                accessControlService.assertCanManageDocument(document, userId);
                return restoreDocumentInternal(document, true);
        }

        @Override
        @Transactional
        public void purgeDocument(UUID documentId) {
                Document document = documentRepository.findById(documentId)
                                .orElseThrow(() -> new RuntimeException("Document not found with id: " + documentId));
                String userId = userContext.requireUserId();
                accessControlService.assertCanManageDocument(document, userId);
                purgeDocumentInternal(document);
        }

        @Override
        @Transactional
        public DocumentResponse renameDocument(UUID documentId, String newName) {
                if (newName == null) {
                        throw new IllegalArgumentException("New document name must not be null");
                }
                String trimmedName = newName.trim();
                if (trimmedName.isEmpty()) {
                        throw new IllegalArgumentException("New document name must not be empty");
                }

                Document document = documentRepository.findById(documentId)
                                .orElseThrow(() -> new RuntimeException("Document not found with id: " + documentId));
                String userId = userContext.requireUserId();
                accessControlService.assertCanModifyDocument(document, userId);

                ensureNotDeleted(document, "Cannot rename a deleted document");
                if (document.getFolder() != null && document.getFolder().isDeleted()) {
                        throw new IllegalStateException(
                                        "Cannot rename document while its parent folder is still in the trash.");
                }

                String currentTitle = document.getTitle();
                if (currentTitle != null && currentTitle.equals(trimmedName)) {
                        return mapToDocumentResponse(document);
                }

                UUID parentFolderId = document.getFolder() != null ? document.getFolder().getId() : null;

                boolean duplicateName = parentFolderId == null
                                ? documentRepository.existsByFolderIsNullAndTitleIgnoreCaseAndIdNot(trimmedName,
                                                documentId)
                                : documentRepository.existsByFolder_IdAndTitleIgnoreCaseAndIdNot(parentFolderId,
                                                trimmedName,
                                                documentId);

                if (duplicateName) {
                        throw new IllegalArgumentException("Document name already exists in the target folder.");
                }

                document.setTitle(trimmedName);

                DocumentVersion currentVersion = document.getCurrentVersion();
                if (currentVersion != null) {
                        currentVersion.setFileName(trimmedName);
                        currentVersion.setVersionNo(currentVersion.getVersionNo() + 1);
                        documentVersionRepository.save(currentVersion);
                }

                documentRepository.save(document);

                log.info("Renamed document {} to '{}'", documentId, trimmedName);

                return mapToDocumentResponse(document);
        }

        @Override
        @Transactional
        public DocumentResponse moveDocument(UUID documentId, UUID targetFolderId) {
                Document document = documentRepository.findById(documentId)
                                .orElseThrow(() -> new RuntimeException("Document not found with id: " + documentId));
                String userId = userContext.requireUserId();
                accessControlService.assertCanModifyDocument(document, userId);

                ensureNotDeleted(document, "Cannot move a deleted document");

                Folder currentFolder = document.getFolder();
                UUID currentFolderId = currentFolder != null ? currentFolder.getId() : null;

                if (Objects.equals(currentFolderId, targetFolderId)) {
                        return mapToDocumentResponse(document);
                }

                Folder targetFolder = null;
                if (targetFolderId != null) {
                        targetFolder = folderRepository.findById(targetFolderId)
                                        .orElseThrow(() -> new IllegalArgumentException("Target folder not found"));
                        accessControlService.assertCanModifyFolder(targetFolder, userId);
                        ensureNotDeleted(targetFolder, "Cannot move document into a deleted folder");
                }

                String title = document.getTitle();
                boolean duplicateName = targetFolderId == null
                                ? documentRepository.existsByFolderIsNullAndTitleIgnoreCaseAndIdNot(title,
                                                documentId)
                                : documentRepository.existsByFolder_IdAndTitleIgnoreCaseAndIdNot(targetFolderId, title,
                                                documentId);

                if (duplicateName) {
                        throw new IllegalArgumentException("Document name already exists in the target folder.");
                }

                DocumentVersion version = document.getCurrentVersion();

                adjustFolderMetricsOnDelete(currentFolder, version);
                document.setFolder(targetFolder);
                documentRepository.save(document);
                adjustFolderMetricsOnRestore(targetFolder, version);

                log.info("Moved document {} to folder {}", documentId,
                                targetFolder != null ? targetFolder.getId() : "root");

                return mapToDocumentResponse(document);
        }

        private void deleteDocumentInternal(Document document, String actorId, boolean adjustFolderMetrics) {
                if (document.isDeleted()) {
                        return;
                }

                DocumentVersion version = document.getCurrentVersion();
                document.markAsDeleted(actorId);
                documentRepository.save(document);

                if (adjustFolderMetrics) {
                        adjustFolderMetricsOnDelete(document.getFolder(), version);
                }

                log.info("Moved document {} to trash", document.getId());
        }

        private DocumentResponse restoreDocumentInternal(Document document, boolean adjustFolderMetrics) {
                if (!document.isDeleted()) {
                        return mapToDocumentResponse(document);
                }

                Folder folder = document.getFolder();
                if (folder != null && folder.isDeleted()) {
                        throw new IllegalStateException(
                                        "Cannot restore document while its parent folder is still in the trash.");
                }

                DocumentVersion version = document.getCurrentVersion();
                document.restore();
                documentRepository.save(document);

                if (adjustFolderMetrics) {
                        adjustFolderMetricsOnRestore(folder, version);
                }

                log.info("Restored document {}", document.getId());
                return mapToDocumentResponse(document);
        }

        private void purgeDocumentInternal(Document document) {
                if (!document.isDeleted()) {
                        throw new IllegalStateException(
                                        "Document must be in trash before it can be permanently deleted.");
                }

                documentRepository.delete(document);
                log.info("Permanently deleted document {}", document.getId());
        }

        private void adjustFolderMetricsOnDelete(Folder folder, DocumentVersion version) {
                if (folder == null) {
                        return;
                }

                int currentCount = folder.getDocCount() != null ? folder.getDocCount() : 0;
                folder.setDocCount(Math.max(0, currentCount - 1));

                long sizeDelta = version != null && version.getSizeBytes() != null ? version.getSizeBytes() : 0L;
                long currentSize = folder.getSize() != null ? folder.getSize() : 0L;
                folder.setSize(Math.max(0L, currentSize - sizeDelta));

                folderRepository.save(folder);
        }

        private void adjustFolderMetricsOnRestore(Folder folder, DocumentVersion version) {
                if (folder == null) {
                        return;
                }

                folder.setDocCount((folder.getDocCount() != null ? folder.getDocCount() : 0) + 1);

                long sizeDelta = version != null && version.getSizeBytes() != null ? version.getSizeBytes() : 0L;
                long currentSize = folder.getSize() != null ? folder.getSize() : 0L;
                folder.setSize(currentSize + sizeDelta);

                folderRepository.save(folder);
        }

        private void ensureNotDeleted(AuditableEntity entity, String message) {
                if (entity != null && entity.isDeleted()) {
                        throw new IllegalStateException(message);
                }
        }

        private String resolveRelativePath(Folder folder, UUID rootFolderId, Map<UUID, Folder> foldersById,
                        Map<UUID, String> pathCache) {
                if (folder == null) {
                        return pathCache.get(rootFolderId);
                }

                UUID folderId = folder.getId();
                if (pathCache.containsKey(folderId)) {
                        return pathCache.get(folderId);
                }

                if (folderId.equals(rootFolderId)) {
                        pathCache.put(folderId, folder.getName());
                        return folder.getName();
                }

                Folder parent = folder.getParent();
                String parentPath;
                if (parent != null) {
                        Folder resolvedParent = foldersById.computeIfAbsent(parent.getId(), id -> parent);
                        parentPath = resolveRelativePath(resolvedParent, rootFolderId, foldersById, pathCache);
                } else {
                        parentPath = folder.getName();
                }

                String path = parentPath != null && !parentPath.isBlank()
                                ? parentPath + "/" + folder.getName()
                                : folder.getName();
                pathCache.put(folderId, path);
                return path;
        }

        private String generateUniqueEntryName(String basePath, String fileName, Set<String> usedEntries) {
                String sanitizedBase = basePath.endsWith("/") ? basePath.substring(0, basePath.length() - 1) : basePath;
                String candidate = sanitizedBase + "/" + fileName;
                if (usedEntries.add(candidate)) {
                        return candidate;
                }

                String name = fileName;
                String extension = "";
                int dotIndex = fileName.lastIndexOf('.');
                if (dotIndex > 0) {
                        name = fileName.substring(0, dotIndex);
                        extension = fileName.substring(dotIndex);
                }

                int counter = 1;
                while (true) {
                        String nextCandidate = String.format("%s/%s(%d)%s", sanitizedBase, name, counter, extension);
                        if (usedEntries.add(nextCandidate)) {
                                return nextCandidate;
                        }
                        counter++;
                }
        }

        private DocumentResponse mapToDocumentResponse(Document document) {
                return DocumentResponse.builder()
                                .id(document.getId())
                                .externalId(document.getExternalId())
                                .title(document.getTitle())
                                .description(document.getDescription())
                                .ownerId(document.getOwnerId())
                                .build();
        }

        private static class DeleteOnCloseFileInputStream extends FilterInputStream {
                private final Path path;

                DeleteOnCloseFileInputStream(Path path) throws IOException {
                        super(Files.newInputStream(path));
                        this.path = path;
                }

                @Override
                public void close() throws IOException {
                        try {
                                super.close();
                        } finally {
                                Files.deleteIfExists(path);
                        }
                }
        }
}
