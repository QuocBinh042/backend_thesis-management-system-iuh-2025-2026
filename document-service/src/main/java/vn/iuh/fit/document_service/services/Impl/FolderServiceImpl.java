package vn.iuh.fit.document_service.services.Impl;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Stream;

import org.springframework.stereotype.Service;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import vn.iuh.fit.document_service.dtos.folder.request.FolderCreateRequest;
import vn.iuh.fit.document_service.dtos.folder.response.FolderCreateResponse;
import vn.iuh.fit.document_service.dtos.folder.response.FolderGetByIdResponse;
import vn.iuh.fit.document_service.dtos.folder.response.FolderTreeNodeResponse;
import vn.iuh.fit.document_service.entity.Document;
import vn.iuh.fit.document_service.entity.DocumentVersion;
import vn.iuh.fit.document_service.entity.Folder;
import vn.iuh.fit.document_service.entity.FolderHierarchy;
import vn.iuh.fit.document_service.enums.EntityStatus;
import vn.iuh.fit.document_service.mappers.FolderMapper;
import vn.iuh.fit.document_service.repository.DocumentRepository;
import vn.iuh.fit.document_service.repository.FolderHierarchyRepository;
import vn.iuh.fit.document_service.repository.FolderRepository;
import vn.iuh.fit.document_service.services.DocumentService;
import vn.iuh.fit.document_service.services.FolderService;
import vn.iuh.fit.document_service.services.grpc.client.UserServiceGrpcClient;
import vn.iuh.grpc.FetcherUserByIdRequest;

@Service
@RequiredArgsConstructor
@Slf4j
public class FolderServiceImpl implements FolderService {
        private final FolderRepository folderRepository;
        private final FolderMapper folderMapper;
        private final UserServiceGrpcClient userServiceGrpcClient;
        private final FolderHierarchyRepository folderHierarchyRepository;
        private final DocumentRepository documentRepository;
        private final DocumentService documentService;

        @Override
        @Transactional
        public FolderCreateResponse createFolder(FolderCreateRequest request) {
                UUID parentId = request.getParentId();

                folderRepository.findByNameAndParentId(request.getName(), parentId)
                                .filter(existing -> isActive(existing.getStatus()))
                                .ifPresent(f -> {
                                        throw new IllegalArgumentException(
                                                        "Folder with the same name already exists in this parent folder.");
                                });

                Folder parent = null;
                if (parentId != null) {
                        parent = folderRepository.findById(parentId)
                                        .orElseThrow(() -> new IllegalArgumentException("Parent folder not found."));
                }

                var userResponse = userServiceGrpcClient.getUserById(
                                FetcherUserByIdRequest.newBuilder()
                                                .setId(request.getOwnerId())
                                                .build());

                if (userResponse == null || userResponse.getId().isEmpty()) {
                        throw new IllegalArgumentException("Owner user not found in Identity Service");
                }

                Folder folder = folderMapper.toEntity(request);
                folder.setParent(parent);
                folder.setOwnerId(request.getOwnerId());
                folder.setInheritPermissions(request.getInheritPermissions());
                folder.setFolderType(request.getFolderType());
                folder.setVisibility(request.getVisibility());

                Folder savedFolder = folderRepository.save(folder);
                log.info("Folder created successfully: {} (Parent: {})",
                                savedFolder.getName(),
                                parent != null ? parent.getId() : "root");

                folderHierarchyRepository.save(FolderHierarchy.builder()
                                .ancestor(savedFolder)
                                .descendant(savedFolder)
                                .depth(0)
                                .build());

                if (parent != null) {
                        List<FolderHierarchy> parentAncestors = folderHierarchyRepository.findByDescendant_Id(parentId);
                        for (FolderHierarchy ph : parentAncestors) {
                                folderHierarchyRepository.save(FolderHierarchy.builder()
                                                .ancestor(ph.getAncestor())
                                                .descendant(savedFolder)
                                                .depth(ph.getDepth() + 1)
                                                .build());
                        }
                }

                return folderMapper.toResponse(savedFolder);
        }

        @Override
        @org.springframework.transaction.annotation.Transactional(readOnly = true)
        public FolderGetByIdResponse getFolderById(UUID id, boolean includeDescendants) {
                Folder folder = folderRepository.findById(id)
                                .orElseThrow(() -> new IllegalArgumentException("Folder not found"));

                if (!isActive(folder.getStatus())) {
                        throw new IllegalStateException("Folder is not active. Please check the trash to view it.");
                }

                return mapFolderToDriveResponse(folder, includeDescendants);
        }

        @Override
        @Transactional
        public FolderCreateResponse renameFolder(UUID id, String newName) {
                if (newName == null) {
                        throw new IllegalArgumentException("New folder name must not be null");
                }

                String trimmedName = newName.trim();
                if (trimmedName.isEmpty()) {
                        throw new IllegalArgumentException("New folder name must not be empty");
                }

                Folder folder = folderRepository.findById(id)
                                .orElseThrow(() -> new IllegalArgumentException("Folder not found"));

                if (trimmedName.equals(folder.getName())) {
                        return folderMapper.toResponse(folder);
                }

                UUID parentId = folder.getParent() != null ? folder.getParent().getId() : null;

                boolean duplicateName = parentId == null
                                ? folderRepository.existsByParentIsNullAndNameIgnoreCaseAndIdNot(trimmedName, id)
                                : folderRepository.existsByParent_IdAndNameIgnoreCaseAndIdNot(parentId, trimmedName,
                                                id);

                if (duplicateName) {
                        throw new IllegalArgumentException(
                                        "Folder with the same name already exists in this parent folder.");
                }

                folder.setName(trimmedName);
                Folder updatedFolder = folderRepository.save(folder);

                log.info("Renamed folder {} to '{}'", id, trimmedName);

                return folderMapper.toResponse(updatedFolder);
        }

        @Override
        @Transactional
        public FolderCreateResponse moveFolder(UUID id, UUID targetParentId) {
                Folder folder = folderRepository.findByIdWithChildren(id)
                                .orElseThrow(() -> new IllegalArgumentException("Folder not found"));

                if (folder.isDeleted()) {
                        throw new IllegalStateException("Cannot move a folder that is in the trash.");
                }

                UUID currentParentId = folder.getParent() != null ? folder.getParent().getId() : null;
                if (Objects.equals(currentParentId, targetParentId)) {
                        return folderMapper.toResponse(folder);
                }

                Folder targetParent = null;
                if (targetParentId != null) {
                        targetParent = folderRepository.findByIdWithAncestors(targetParentId)
                                        .orElseThrow(() -> new IllegalArgumentException(
                                                        "Target parent folder not found"));

                        if (targetParent.isDeleted()) {
                                throw new IllegalStateException("Cannot move folder into a deleted folder.");
                        }

                        if (targetParent.getId().equals(id)) {
                                throw new IllegalArgumentException("Cannot move a folder into itself.");
                        }

                        boolean targetIsDescendant = folderHierarchyRepository.findByDescendant_Id(targetParentId)
                                        .stream()
                                        .anyMatch(rel -> rel.getAncestor().getId().equals(id));

                        if (targetIsDescendant) {
                                throw new IllegalArgumentException("Cannot move a folder into its descendant.");
                        }
                }

                boolean duplicateName = targetParentId == null
                                ? folderRepository.existsByParentIsNullAndNameIgnoreCaseAndIdNot(folder.getName(), id)
                                : folderRepository.existsByParent_IdAndNameIgnoreCaseAndIdNot(targetParentId,
                                                folder.getName(),
                                                id);

                if (duplicateName) {
                        throw new IllegalArgumentException(
                                        "Folder with the same name already exists in the target location.");
                }

                folder.setParent(targetParent);
                folderRepository.save(folder);

                rebuildHierarchyForSubtree(folder);

                log.info("Moved folder {} under parent {}", id,
                                targetParent != null ? targetParent.getId() : "root");

                return folderMapper.toResponse(folder);
        }

        @Override
        @org.springframework.transaction.annotation.Transactional(readOnly = true)
        public List<FolderTreeNodeResponse> getFolderTree(UUID parentId) {
                List<Folder> folders;
                if (parentId == null) {
                        folders = folderRepository.findAllByParentIsNull();
                } else {
                        Folder parent = folderRepository.findById(parentId)
                                        .orElseThrow(() -> new IllegalArgumentException("Parent folder not found"));
                        if (!isActive(parent.getStatus())) {
                                throw new IllegalStateException("Cannot browse folders under a deleted parent.");
                        }
                        folders = folderRepository.findAllByParent_Id(parentId);
                }

                List<Folder> activeFolders = folders.stream()
                                .filter(folder -> isActive(folder.getStatus()))
                                .toList();

                if (activeFolders.isEmpty()) {
                        return List.of();
                }

                List<UUID> folderIds = activeFolders.stream()
                                .map(Folder::getId)
                                .toList();

                Map<UUID, Long> childCountMap = new HashMap<>();
                List<Object[]> counts = folderRepository.countActiveChildren(folderIds, EntityStatus.ACTIVE);
                for (Object[] row : counts) {
                        UUID parentKey = (UUID) row[0];
                        Long childCount = row[1] != null ? ((Number) row[1]).longValue() : 0L;
                        childCountMap.put(parentKey, childCount);
                }

                return activeFolders.stream()
                                .map(folder -> FolderTreeNodeResponse.builder()
                                                .id(folder.getId())
                                                .name(folder.getName())
                                                .parentId(folder.getParent() != null ? folder.getParent().getId()
                                                                : null)
                                                .hasChildren(childCountMap.getOrDefault(folder.getId(), 0L) > 0)
                                                .build())
                                .toList();
        }

        @Override
        @org.springframework.transaction.annotation.Transactional(readOnly = true)
        public List<FolderGetByIdResponse> getFullTree(UUID rootFolderId) {
                if (rootFolderId != null) {
                        Folder root = folderRepository.findById(rootFolderId)
                                        .orElseThrow(() -> new IllegalArgumentException("Folder not found"));
                        if (!isActive(root.getStatus())) {
                                throw new IllegalStateException(
                                                "Folder is not active. Please check the trash to view it.");
                        }
                        return List.of(mapFolderToDriveResponse(root, true));
                }

                List<FolderGetByIdResponse> tree = new ArrayList<>();

                List<Folder> rootFolders = folderRepository.findAllByParentIsNull().stream()
                                .filter(folder -> isActive(folder.getStatus()))
                                .toList();

                for (Folder folder : rootFolders) {
                        tree.add(mapFolderToDriveResponse(folder, true));
                }

                documentRepository.findByFolderIsNull().stream()
                                .filter(doc -> isActive(doc.getStatus()))
                                .map(doc -> mapDocumentToTreeNode(doc, null))
                                .forEach(tree::add);

                return tree;
        }

        @Override
        @Transactional
        public void deleteFolder(UUID id, String actorId) {
                if (actorId == null) {
                        throw new IllegalArgumentException("actorId is required to delete a folder");
                }

                Folder folder = folderRepository.findById(id)
                                .orElseThrow(() -> new IllegalArgumentException("Folder not found"));

                if (folder.isDeleted()) {
                        return;
                }

                deleteFolderRecursive(folder, actorId);
        }

        @Override
        @Transactional
        public FolderCreateResponse restoreFolder(UUID id) {
                Folder folder = folderRepository.findById(id)
                                .orElseThrow(() -> new IllegalArgumentException("Folder not found"));

                restoreFolderRecursive(folder);

                log.info("Restored folder {}", id);
                return folderMapper.toResponse(folder);
        }

        @Override
        @Transactional
        public void purgeFolder(UUID id) {
                Folder folder = folderRepository.findById(id)
                                .orElseThrow(() -> new IllegalArgumentException("Folder not found"));

                purgeFolderRecursive(folder);
        }

        private FolderGetByIdResponse mapFolderToBasicResponse(Folder folder) {
                List<Folder> activeChildren = getActiveChildFolders(folder);
                List<Document> activeDocuments = getActiveDocuments(folder);

                int activeDocumentCount = activeDocuments.size();
                int totalItems = activeDocumentCount + activeChildren.size();
                long totalSizeBytes = calculateTotalSize(activeDocuments);

                return FolderGetByIdResponse.builder()
                                .id(folder.getId())
                                .name(folder.getName())
                                .parentId(folder.getParent() != null ? folder.getParent().getId() : null)
                                .ownerId(folder.getOwnerId())
                                .folderType(folder.getFolderType() != null ? folder.getFolderType().name() : null)
                                .docCount(activeDocumentCount)
                                .totalSizeBytes(totalSizeBytes)
                                .itemsCount(totalItems)
                                .visibility(folder.getVisibility() != null ? folder.getVisibility().name() : null)
                                .inheritPermissions(folder.getInheritPermissions())
                                .type("FOLDER")
                                .createdAt(folder.getCreatedAt())
                                .updatedAt(folder.getUpdatedAt())
                                .deletedAt(folder.getDeletedAt())
                                .deletedBy(folder.getDeletedBy())
                                .status(folder.getStatus() != null ? folder.getStatus().name() : null)
                                .children(List.of())
                                .ancestors(List.of())
                                .build();
        }

        private FolderGetByIdResponse mapFolderToDriveResponse(Folder folder, boolean includeDescendants) {

                List<Document> activeDocuments = getActiveDocuments(folder);
                List<Folder> activeChildren = getActiveChildFolders(folder);

                List<FolderGetByIdResponse> documentResponses = activeDocuments.stream()
                                .map(doc -> mapDocumentToTreeNode(doc, folder.getId()))
                                .toList();

                List<FolderGetByIdResponse> childrenResponses;
                if (includeDescendants) {
                        childrenResponses = activeChildren.stream()
                                        .map(child -> mapFolderToDriveResponse(child, true))
                                        .toList();
                } else {
                        childrenResponses = activeChildren.stream()
                                        .map(this::mapFolderToBasicResponse)
                                        .toList();
                }

                List<FolderGetByIdResponse> combinedChildren = Stream
                                .concat(childrenResponses.stream(), documentResponses.stream())
                                .toList();

                List<FolderGetByIdResponse.AncestorDTO> ancestors = new ArrayList<>();
                Folder current = folder.getParent();
                while (current != null) {
                        ancestors.add(new FolderGetByIdResponse.AncestorDTO(current.getId(), current.getName()));

                        current = current.getParent();
                }
                Collections.reverse(ancestors);

                int activeDocumentCount = activeDocuments.size();
                int totalItems = activeDocumentCount + activeChildren.size();
                long totalSizeBytes = calculateTotalSize(activeDocuments);

                return FolderGetByIdResponse.builder()
                                .id(folder.getId())
                                .name(folder.getName())
                                .parentId(folder.getParent() != null ? folder.getParent().getId() : null)
                                .ownerId(folder.getOwnerId())
                                .folderType(folder.getFolderType() != null ? folder.getFolderType().name() : null)
                                .docCount(activeDocumentCount)
                                .totalSizeBytes(totalSizeBytes)
                                .itemsCount(totalItems)
                                .visibility(folder.getVisibility() != null ? folder.getVisibility().name() : null)
                                .inheritPermissions(folder.getInheritPermissions())
                                .type("FOLDER")
                                .createdAt(folder.getCreatedAt())
                                .updatedAt(folder.getUpdatedAt())
                                .deletedAt(folder.getDeletedAt())
                                .deletedBy(folder.getDeletedBy())
                                .status(folder.getStatus() != null ? folder.getStatus().name() : null)
                                .children(combinedChildren)
                                .ancestors(ancestors)
                                .build();
        }

        private List<Folder> getActiveChildFolders(Folder folder) {
                return safeChildren(folder).stream()
                                .filter(child -> isActive(child.getStatus()))
                                .toList();
        }

        private List<Document> getActiveDocuments(Folder folder) {
                return documentRepository.findByFolderId(folder.getId()).stream()
                                .filter(doc -> isActive(doc.getStatus()))
                                .toList();
        }

        private long calculateTotalSize(List<Document> documents) {
                return documents.stream()
                                .map(Document::getCurrentVersion)
                                .filter(version -> version != null && version.getSizeBytes() != null)
                                .mapToLong(DocumentVersion::getSizeBytes)
                                .sum();
        }

        private boolean isActive(EntityStatus status) {
                return status == null || status == EntityStatus.ACTIVE;
        }

        private void rebuildHierarchyForSubtree(Folder root) {
                Set<UUID> descendantIds = new HashSet<>();
                descendantIds.add(root.getId());

                folderHierarchyRepository.findByAncestor_Id(root.getId()).forEach(rel -> {
                        descendantIds.add(rel.getDescendant().getId());
                });

                for (UUID descendantId : descendantIds) {
                        List<FolderHierarchy> descendantRelations = folderHierarchyRepository
                                        .findByDescendant_Id(descendantId);
                        if (!descendantRelations.isEmpty()) {
                                folderHierarchyRepository.deleteAll(descendantRelations);
                        }
                }

                List<Folder> subtreeFolders = new ArrayList<>();
                collectSubtree(root, subtreeFolders);

                for (Folder node : subtreeFolders) {
                        folderHierarchyRepository.save(FolderHierarchy.builder()
                                        .ancestor(node)
                                        .descendant(node)
                                        .depth(0)
                                        .build());

                        Folder ancestor = node.getParent();
                        int depth = 1;
                        while (ancestor != null) {
                                folderHierarchyRepository.save(FolderHierarchy.builder()
                                                .ancestor(ancestor)
                                                .descendant(node)
                                                .depth(depth)
                                                .build());
                                ancestor = ancestor.getParent();
                                depth++;
                        }
                }
        }

        private void collectSubtree(Folder current, List<Folder> acc) {
                acc.add(current);
                for (Folder child : safeChildren(current)) {
                        collectSubtree(child, acc);
                }
        }

        private FolderGetByIdResponse mapDocumentToTreeNode(Document document, UUID parentId) {
                DocumentVersion version = document.getCurrentVersion();
                return FolderGetByIdResponse.builder()
                                .id(document.getId())
                                .name(document.getTitle())
                                .parentId(parentId)
                                .ownerId(document.getOwnerId())
                                .type("DOCUMENT")
                                .mimeType(version != null ? version.getMimeType() : null)
                                .sizeBytes(version != null ? version.getSizeBytes() : null)
                                .status(document.getStatus() != null ? document.getStatus().name() : null)
                                .reviewStatus(document.getReviewStatus() != null
                                                ? document.getReviewStatus().name()
                                                : null)
                                .visibility(document.getVisibility() != null
                                                ? document.getVisibility().name()
                                                : null)
                                .createdAt(document.getCreatedAt())
                                .updatedAt(document.getUpdatedAt())
                                .deletedAt(document.getDeletedAt())
                                .deletedBy(document.getDeletedBy())
                                .children(null)
                                .build();
        }

        private void deleteFolderRecursive(Folder folder, String actorId) {
                if (folder.isDeleted()) {
                        return;
                }

                for (Folder child : new ArrayList<>(safeChildren(folder))) {
                        deleteFolderRecursive(child, actorId);
                }

                for (Document doc : new ArrayList<>(safeDocuments(folder))) {
                        documentService.deleteDocument(doc.getId(), actorId);
                }

                folder.markAsDeleted(actorId);
                folderRepository.save(folder);
                log.info("Moved folder {} to trash", folder.getId());
        }

        private void restoreFolderRecursive(Folder folder) {
                if (folder.isDeleted()) {
                        folder.restore();
                        folderRepository.save(folder);
                }

                for (Document doc : new ArrayList<>(safeDocuments(folder))) {
                        documentService.restoreDocument(doc.getId());
                }

                for (Folder child : new ArrayList<>(safeChildren(folder))) {
                        restoreFolderRecursive(child);
                }
        }

        private void purgeFolderRecursive(Folder folder) {
                if (!folder.isDeleted()) {
                        throw new IllegalStateException(
                                        "Folder must be moved to trash before it can be permanently deleted.");
                }

                for (Folder child : new ArrayList<>(safeChildren(folder))) {
                        purgeFolderRecursive(child);
                }

                for (Document doc : new ArrayList<>(safeDocuments(folder))) {
                        documentService.purgeDocument(doc.getId());
                }

                folderRepository.delete(folder);
                log.info("Permanently deleted folder {}", folder.getId());
        }

        private List<Folder> safeChildren(Folder folder) {
                return folder.getChildren() != null ? folder.getChildren() : List.of();
        }

        private List<Document> safeDocuments(Folder folder) {
                return folder.getDocuments() != null ? folder.getDocuments() : List.of();
        }
}
