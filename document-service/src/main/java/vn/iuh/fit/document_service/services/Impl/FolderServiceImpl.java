package vn.iuh.fit.document_service.services.Impl;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Stream;

import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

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
import vn.iuh.fit.document_service.enums.VisibilityType;
import vn.iuh.fit.document_service.enums.FolderType;
import vn.iuh.fit.document_service.mappers.FolderMapper;
import vn.iuh.fit.document_service.repository.DocumentRepository;
import vn.iuh.fit.document_service.repository.FolderHierarchyRepository;
import vn.iuh.fit.document_service.repository.FolderRepository;
import vn.iuh.fit.document_service.services.DocumentService;
import vn.iuh.fit.document_service.services.FolderService;
import vn.iuh.fit.document_service.services.grpc.client.UserServiceGrpcClient;
import vn.iuh.fit.document_service.security.RequestUserContext;
import vn.iuh.fit.document_service.security.AccessControlService;
import vn.iuh.grpc.FetcherUserByIdRequest;

@Service
@RequiredArgsConstructor
@Slf4j
public class FolderServiceImpl implements FolderService {
        private static final UUID GLOBAL_ROOT_ID = UUID.fromString("3a4d4f9e-683e-4817-bbd3-4f59d6769a32");
        private final FolderRepository folderRepository;
        private final FolderMapper folderMapper;
        private final UserServiceGrpcClient userServiceGrpcClient;
        private final FolderHierarchyRepository folderHierarchyRepository;
        private final DocumentRepository documentRepository;
        private final DocumentService documentService;
        private final RequestUserContext userContext;
        private final AccessControlService accessControlService;

        @Override
        @Transactional
        public FolderCreateResponse createFolder(FolderCreateRequest request) {
                Folder globalRoot = ensureGlobalRoot();
                UUID parentId = request.getParentId();
                if (parentId == null) {
                        parentId = globalRoot.getId();
                }
                String userId = userContext.requireUserId();
                request.setOwnerId(userId);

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
                        accessControlService.assertCanModifyFolder(parent, userId);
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
                String userId = userContext.requireUserId();
                Folder folder;

                if (GLOBAL_ROOT_ID.equals(id)) {
                        folder = ensureGlobalRoot();
                        ensurePersonalRoot(userId);
                } else {
                        folder = folderRepository.findById(id)
                                        .orElseThrow(() -> new IllegalArgumentException("Folder not found"));
                }

                if (!isActive(folder.getStatus())) {
                        throw new IllegalStateException("Folder is not active. Please check the trash to view it.");
                }

                accessControlService.assertCanViewFolder(folder, userId);

                return mapFolderToDriveResponse(folder, includeDescendants, userId);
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

                if (GLOBAL_ROOT_ID.equals(id)) {
                        throw new IllegalStateException("Cannot rename the global root folder");
                }

                Folder folder = folderRepository.findById(id)
                                .orElseThrow(() -> new IllegalArgumentException("Folder not found"));
                String userId = userContext.requireUserId();
                accessControlService.assertCanModifyFolder(folder, userId);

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
                if (GLOBAL_ROOT_ID.equals(id)) {
                        throw new IllegalStateException("Cannot move the global root folder");
                }

                Folder folder = folderRepository.findByIdWithChildren(id)
                                .orElseThrow(() -> new IllegalArgumentException("Folder not found"));
                String userId = userContext.requireUserId();
                accessControlService.assertCanModifyFolder(folder, userId);

                if (folder.isDeleted()) {
                        throw new IllegalStateException("Cannot move a folder that is in the trash.");
                }

                UUID currentParentId = folder.getParent() != null ? folder.getParent().getId() : null;
                if (Objects.equals(currentParentId, targetParentId)) {
                        return folderMapper.toResponse(folder);
                }

                Folder targetParent;
                if (targetParentId == null) {
                        targetParent = ensureGlobalRoot();
                        targetParentId = targetParent.getId();
                } else if (GLOBAL_ROOT_ID.equals(targetParentId)) {
                        targetParent = ensureGlobalRoot();
                } else {
                        targetParent = folderRepository.findByIdWithAncestors(targetParentId)
                                        .orElseThrow(() -> new IllegalArgumentException(
                                                        "Target parent folder not found"));
                        accessControlService.assertCanModifyFolder(targetParent, userId);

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

                boolean duplicateName = folderRepository.existsByParent_IdAndNameIgnoreCaseAndIdNot(targetParentId,
                                folder.getName(), id);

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
                String userId = userContext.requireUserId();
                Folder globalRoot = ensureGlobalRoot();

                if (parentId == null) {
                        ensurePersonalRoot(userId);
                        if (!accessControlService.canViewFolder(globalRoot, userId)) {
                                return List.of();
                        }
                        boolean hasChildren = !getActiveChildFolders(globalRoot, userId).isEmpty()
                                        || !getActiveDocuments(globalRoot, userId).isEmpty();
                        return List.of(FolderTreeNodeResponse.builder()
                                        .id(globalRoot.getId())
                                        .name(globalRoot.getName())
                                        .parentId(null)
                                        .hasChildren(hasChildren)
                                        .build());
                }

                if (GLOBAL_ROOT_ID.equals(parentId)) {
                        ensurePersonalRoot(userId);
                }

                Folder parent = folderRepository.findById(parentId)
                                .orElseThrow(() -> new IllegalArgumentException("Parent folder not found"));
                if (!isActive(parent.getStatus())) {
                        throw new IllegalStateException("Cannot browse folders under a deleted parent.");
                }
                accessControlService.assertCanViewFolder(parent, userId);

                List<Folder> activeFolders = getActiveChildFolders(parent, userId);

                if (activeFolders.isEmpty()) {
                        return List.of();
                }

                return activeFolders.stream()
                                .map(folder -> FolderTreeNodeResponse.builder()
                                                .id(folder.getId())
                                                .name(folder.getName())
                                                .parentId(folder.getParent() != null ? folder.getParent().getId()
                                                                : null)
                                                .hasChildren(!getActiveChildFolders(folder, userId).isEmpty()
                                                                || !getActiveDocuments(folder, userId).isEmpty())
                                                .build())
                                .toList();
        }

        @Override
        @org.springframework.transaction.annotation.Transactional(readOnly = true)
        public List<FolderGetByIdResponse> getFullTree(UUID rootFolderId) {
                String userId = userContext.requireUserId();
                if (rootFolderId != null) {
                        if (GLOBAL_ROOT_ID.equals(rootFolderId)) {
                                Folder root = ensureGlobalRoot();
                                ensurePersonalRoot(userId);
                                if (!accessControlService.canViewFolder(root, userId)) {
                                        return List.of();
                                }
                                return List.of(mapFolderToDriveResponse(root, true, userId));
                        }

                        Folder root = folderRepository.findById(rootFolderId)
                                        .orElseThrow(() -> new IllegalArgumentException("Folder not found"));
                        if (!isActive(root.getStatus())) {
                                throw new IllegalStateException(
                                                "Folder is not active. Please check the trash to view it.");
                        }
                        accessControlService.assertCanViewFolder(root, userId);
                        return List.of(mapFolderToDriveResponse(root, true, userId));
                }

                Folder globalRoot = ensureGlobalRoot();
                ensurePersonalRoot(userId);
                if (!accessControlService.canViewFolder(globalRoot, userId)) {
                        return List.of();
                }
                return List.of(mapFolderToDriveResponse(globalRoot, true, userId));
        }

        @Override
        @Transactional
        public FolderGetByIdResponse getUserRoot(boolean includeDescendants) {
                String userId = userContext.requireUserId();
                Folder root = ensurePersonalRoot(userId);
                return mapFolderToDriveResponse(root, includeDescendants, userId);
        }

        @Override
        @Transactional
        public void deleteFolder(UUID id, String actorId) {
                if (GLOBAL_ROOT_ID.equals(id)) {
                        throw new IllegalStateException("Cannot delete the global root folder");
                }

                String userId = userContext.requireUserId();

                Folder folder = folderRepository.findById(id)
                                .orElseThrow(() -> new IllegalArgumentException("Folder not found"));

                accessControlService.assertCanManageFolder(folder, userId);

                if (folder.isDeleted()) {
                        return;
                }

                deleteFolderRecursive(folder, userId);
        }

        @Override
        @Transactional
        public FolderCreateResponse restoreFolder(UUID id) {
                if (GLOBAL_ROOT_ID.equals(id)) {
                        throw new IllegalStateException("Cannot restore the global root folder");
                }

                Folder folder = folderRepository.findById(id)
                                .orElseThrow(() -> new IllegalArgumentException("Folder not found"));
                String userId = userContext.requireUserId();
                accessControlService.assertCanManageFolder(folder, userId);

                restoreFolderRecursive(folder);

                log.info("Restored folder {}", id);
                return folderMapper.toResponse(folder);
        }

        @Override
        @Transactional
        public void purgeFolder(UUID id) {
                if (GLOBAL_ROOT_ID.equals(id)) {
                        throw new IllegalStateException("Cannot purge the global root folder");
                }

                Folder folder = folderRepository.findById(id)
                                .orElseThrow(() -> new IllegalArgumentException("Folder not found"));
                String userId = userContext.requireUserId();
                accessControlService.assertCanManageFolder(folder, userId);

                purgeFolderRecursive(folder);
        }

        private FolderGetByIdResponse mapFolderToBasicResponse(Folder folder, String userId) {
                List<Folder> activeChildren = getActiveChildFolders(folder, userId);
                List<Document> activeDocuments = getActiveDocuments(folder, userId);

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

        private FolderGetByIdResponse mapFolderToDriveResponse(Folder folder, boolean includeDescendants,
                        String userId) {

                List<Document> activeDocuments = getActiveDocuments(folder, userId);
                List<Folder> activeChildren = getActiveChildFolders(folder, userId);

                List<FolderGetByIdResponse> documentResponses = activeDocuments.stream()
                                .map(doc -> mapDocumentToTreeNode(doc, folder.getId()))
                                .toList();

                List<FolderGetByIdResponse> childrenResponses;
                if (includeDescendants) {
                        childrenResponses = activeChildren.stream()
                                        .map(child -> mapFolderToDriveResponse(child, true, userId))
                                        .toList();
                } else {
                        childrenResponses = activeChildren.stream()
                                        .map(child -> mapFolderToBasicResponse(child, userId))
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

        private List<Folder> getActiveChildFolders(Folder folder, String userId) {
                return safeChildren(folder).stream()
                                .filter(child -> isActive(child.getStatus()))
                                .filter(child -> accessControlService.canViewFolder(child, userId))
                                .toList();
        }

        private List<Document> getActiveDocuments(Folder folder, String userId) {
                return documentRepository.findByFolderId(folder.getId()).stream()
                                .filter(doc -> isActive(doc.getStatus()))
                                .filter(doc -> accessControlService.canViewDocument(doc, userId))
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

        private Folder ensurePersonalRoot(String userId) {
                Folder globalRoot = ensureGlobalRoot();
                Folder existing = folderRepository.findFirstByOwnerIdAndParent_Id(userId, globalRoot.getId())
                                .orElse(null);
                if (existing != null) {
                        boolean changed = false;
                        if (existing.isDeleted()) {
                                existing.restore();
                                changed = true;
                        }
                        if (existing.getParent() == null || !GLOBAL_ROOT_ID.equals(existing.getParent().getId())) {
                                existing.setParent(globalRoot);
                                changed = true;
                        }
                        if (changed) {
                                folderRepository.save(existing);
                                rebuildHierarchyForSubtree(existing);
                        }
                        return existing;
                }

                var userResponse = userServiceGrpcClient.getUserById(
                                FetcherUserByIdRequest.newBuilder()
                                                .setId(userId)
                                                .build());

                String baseName = userResponse != null && StringUtils.hasText(userResponse.getFullName())
                                ? userResponse.getFullName()
                                : "Workspace";
                String suffix = userId.length() > 8 ? userId.substring(0, 8) : userId;
                String rootName = String.format("%s Drive (%s)", baseName, suffix);

                Folder personalRoot = Folder.builder()
                                .name(rootName)
                                .parent(globalRoot)
                                .ownerId(userId)
                                .folderType(FolderType.NORMAL)
                                .visibility(VisibilityType.PRIVATE)
                                .inheritPermissions(true)
                                .docCount(0)
                                .size(0L)
                                .build();

                Folder savedRoot = folderRepository.save(personalRoot);
                folderHierarchyRepository.save(FolderHierarchy.builder()
                                .ancestor(savedRoot)
                                .descendant(savedRoot)
                                .depth(0)
                                .build());

                List<FolderHierarchy> globalHierarchy = folderHierarchyRepository.findByDescendant_Id(globalRoot.getId());
                for (FolderHierarchy relation : globalHierarchy) {
                        int depth = (relation.getDepth() == null ? 0 : relation.getDepth()) + 1;
                        folderHierarchyRepository.save(FolderHierarchy.builder()
                                        .ancestor(relation.getAncestor())
                                        .descendant(savedRoot)
                                        .depth(depth)
                                        .build());
                }

                return savedRoot;
        }

        private Folder ensureGlobalRoot() {
                return folderRepository.findById(GLOBAL_ROOT_ID)
                                .map(root -> {
                                        if (root.isDeleted()) {
                                                root.restore();
                                        }
                                        root.setVisibility(VisibilityType.PUBLIC);
                                        root.setOwnerId(StringUtils.hasText(root.getOwnerId()) ? root.getOwnerId() : "SYSTEM");
                                        root.setFolderType(FolderType.SYSTEM);
                                        root.setParent(null);
                                        root.setInheritPermissions(true);
                                        Folder saved = folderRepository.save(root);
                                        ensureRootHierarchy(saved);
                                        return saved;
                                })
                                .orElseGet(() -> {
                                        Folder root = Folder.builder()
                                                        .id(GLOBAL_ROOT_ID)
                                                        .name("Shared Workspace")
                                                        .ownerId("SYSTEM")
                                                        .folderType(FolderType.SYSTEM)
                                                        .visibility(VisibilityType.PUBLIC)
                                                        .inheritPermissions(true)
                                                        .docCount(0)
                                                        .size(0L)
                                                        .build();
                                        Folder saved = folderRepository.save(root);
                                        ensureRootHierarchy(saved);
                                        return saved;
                                });
        }

        private void ensureRootHierarchy(Folder root) {
                List<FolderHierarchy> relations = folderHierarchyRepository.findByDescendant_Id(root.getId());
                boolean hasSelf = relations.stream()
                                .anyMatch(rel -> rel.getAncestor().getId().equals(root.getId())
                                                && (rel.getDepth() == null || rel.getDepth() == 0));
                if (!hasSelf) {
                        folderHierarchyRepository.save(FolderHierarchy.builder()
                                        .ancestor(root)
                                        .descendant(root)
                                        .depth(0)
                                        .build());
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
