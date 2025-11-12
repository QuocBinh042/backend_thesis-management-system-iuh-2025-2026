package vn.iuh.fit.document_service.services.Impl;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.Objects;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import vn.iuh.fit.document_service.dtos.permission.PermissionRights;
import vn.iuh.fit.document_service.dtos.permission.request.PermissionGrantRequest;
import vn.iuh.fit.document_service.dtos.permission.request.PermissionUpdateRequest;
import vn.iuh.fit.document_service.dtos.permission.response.PermissionBreadcrumb;
import vn.iuh.fit.document_service.dtos.permission.response.PermissionEntityContext;
import vn.iuh.fit.document_service.dtos.permission.response.PermissionListResponse;
import vn.iuh.fit.document_service.dtos.permission.response.PermissionPrincipalResponse;
import vn.iuh.fit.document_service.dtos.permission.response.PermissionResponse;
import vn.iuh.fit.document_service.entity.Document;
import vn.iuh.fit.document_service.entity.Folder;
import vn.iuh.fit.document_service.entity.FolderHierarchy;
import vn.iuh.fit.document_service.entity.Permission;
import vn.iuh.fit.document_service.enums.AccessRole;
import vn.iuh.fit.document_service.enums.EntityType;
import vn.iuh.fit.document_service.enums.PrincipalType;
import vn.iuh.fit.document_service.enums.VisibilityType;
import vn.iuh.fit.document_service.exceptions.AuthorizationException;
import vn.iuh.fit.document_service.exceptions.ResourceNotFoundException;
import vn.iuh.fit.document_service.mappers.PermissionMapper;
import vn.iuh.fit.document_service.repository.DocumentRepository;
import vn.iuh.fit.document_service.repository.FolderHierarchyRepository;
import vn.iuh.fit.document_service.repository.FolderRepository;
import vn.iuh.fit.document_service.repository.PermissionRepository;
import vn.iuh.fit.document_service.services.PermissionService;
import vn.iuh.fit.document_service.services.PrincipalDirectoryService;
import vn.iuh.fit.document_service.services.ShareLinkService;

@Service
@RequiredArgsConstructor
@Slf4j
public class PermissionServiceImp implements PermissionService {

    private static final int MAX_INHERITANCE_DEPTH = 32;

    private final PermissionRepository permissionRepository;
    private final PermissionMapper permissionMapper;
    private final DocumentRepository documentRepository;
    private final FolderRepository folderRepository;
    private final FolderHierarchyRepository folderHierarchyRepository;
    private final PrincipalDirectoryService principalDirectoryService;
    private final ShareLinkService shareLinkService;

    @Override
    @Transactional(readOnly = true)
    public PermissionListResponse getPermissions(EntityType entityType, UUID entityId, boolean includeInherited) {
        return switch (entityType) {
            case DOCUMENT -> buildDocumentPermissions(entityId, includeInherited);
            case FOLDER -> buildFolderPermissions(entityId, includeInherited);
            default -> throw new IllegalArgumentException("Unsupported entity type for permissions: " + entityType);
        };
    }

    @Override
    @Transactional
    public PermissionResponse grantPermission(PermissionGrantRequest request) {
        EntityDescriptor descriptor = loadEntityDescriptor(request.getEntityType(), request.getEntityId());

        assertGrantorCanManage(descriptor, request.getGrantorId());

        String principalId = request.getPrincipalType() == PrincipalType.PUBLIC ? null : request.getPrincipalId();

        Optional<Permission> existing = permissionRepository.findOneForPrincipal(
                request.getEntityType(),
                request.getEntityId(),
                request.getPrincipalType(),
                principalId);

        Permission permission = existing.orElseGet(Permission::new);

        PermissionRights rights = deriveRights(request.getAccessRole(), request.getRights());

        permission.setEntityType(request.getEntityType());
        permission.setEntityId(request.getEntityId());
        permission.setDocumentId(request.getEntityType() == EntityType.DOCUMENT ? request.getEntityId() : null);
        if (request.getPrincipalType() == PrincipalType.PUBLIC) {
            permission.setObjectId(null);
        } else {
            permission.setObjectId(request.getObjectId());
        }
        permission.setPrincipalType(request.getPrincipalType());
        permission.setPrincipalId(principalId);
        permission.setRights(permissionMapper.toJsonNode(rights));
        permission.setGrantorId(request.getGrantorId());
        permission.setGrantedAt(Instant.now());
        permission.setExpiredAt(request.getExpiredAt());
        if (request.getPrincipalType() == PrincipalType.PUBLIC) {
            permission.setShareTokenId(permission.getShareTokenId() != null ? permission.getShareTokenId()
                    : UUID.randomUUID().toString());
            permission.setLinkCreatedAt(Instant.now());
            permission.setLinkRevokedAt(null);
        }
        permissionRepository.save(permission);

        updateVisibility(descriptor);

        return toPermissionResponse(permission, false, null, null, null);
    }

    @Override
    @Transactional
    public PermissionResponse updatePermission(UUID permissionId, PermissionUpdateRequest request) {
        Permission permission = permissionRepository.findById(permissionId)
                .orElseThrow(() -> new ResourceNotFoundException("Permission not found"));

        PermissionRights rights = deriveRights(request.getAccessRole(), request.getRights());
        permission.setRights(permissionMapper.toJsonNode(rights));

        if (request.isRemoveExpiration()) {
            permission.setExpiredAt(null);
        } else {
            permission.setExpiredAt(request.getExpiredAt());
        }
        if (permission.getPrincipalType() == PrincipalType.PUBLIC) {
            if (permission.getShareTokenId() == null) {
                permission.setShareTokenId(UUID.randomUUID().toString());
            }
            permission.setLinkRevokedAt(null);
        }

        permissionRepository.save(permission);

        updateVisibility(loadEntityDescriptor(permission.getEntityType(), permission.getEntityId()));

        return toPermissionResponse(permission, false, null, null, null);
    }

    @Override
    @Transactional
    public void revokePermission(UUID permissionId) {
        Permission permission = permissionRepository.findById(permissionId)
                .orElseThrow(() -> new ResourceNotFoundException("Permission not found"));

        permissionRepository.delete(permission);

        updateVisibility(loadEntityDescriptor(permission.getEntityType(), permission.getEntityId()));
    }

    @Override
    @Transactional(readOnly = true)
    public PermissionPrincipalResponse searchPrincipals(String email) {
        if (!StringUtils.hasText(email)) {
            throw new IllegalArgumentException("Email is required");
        }

        PermissionPrincipalResponse principal = principalDirectoryService.findUserByEmail(email.trim());
        if (principal == null) {
            throw new ResourceNotFoundException("User not found with email: " + email);
        }
        return principal;
    }

    @Override
    @Transactional(readOnly = true)
    public PermissionResponse resolveShareLink(String token) {
        ShareLinkService.ShareLinkClaims claims = shareLinkService.parseToken(token);
        Permission permission = permissionRepository.findById(claims.permissionId())
                .orElseThrow(() -> new ResourceNotFoundException("Permission not found"));

        if (permission.getPrincipalType() != PrincipalType.PUBLIC) {
            throw new AuthorizationException("Liên kết chia sẻ không hợp lệ.");
        }
        if (!permission.getEntityId().equals(claims.entityId())) {
            throw new AuthorizationException("Liên kết chia sẻ không khớp với tài nguyên.");
        }
        if (!Objects.equals(permission.getShareTokenId(), claims.shareTokenId())) {
            throw new AuthorizationException("Liên kết chia sẻ đã bị thu hồi.");
        }
        if (permission.getLinkRevokedAt() != null) {
            throw new AuthorizationException("Liên kết chia sẻ đã bị thu hồi.");
        }

        return toPermissionResponse(permission, false, null, null, null);
    }

    @Override
    @Transactional(readOnly = true)
    public PermissionRights resolveEffectiveRights(EntityType entityType, UUID entityId, String userId) {
        if (!StringUtils.hasText(userId)) {
            return null;
        }
        EntityDescriptor descriptor = loadEntityDescriptor(entityType, entityId);
        if (userId.equals(descriptor.ownerId())) {
            return PermissionRights.ofRole(AccessRole.OWNER);
        }
        return resolveEffectiveRights(descriptor, userId);
    }

    private PermissionListResponse buildDocumentPermissions(UUID documentId, boolean includeInherited) {
        Document document = documentRepository.findById(documentId)
                .orElseThrow(() -> new ResourceNotFoundException("Document not found"));

        List<Permission> allDirectPermissions = permissionRepository.findByEntityTypeAndEntityId(EntityType.DOCUMENT,
                documentId);

        PermissionResponse linkSharing = extractLinkSharing(allDirectPermissions);
        List<PermissionResponse> directResponses = allDirectPermissions.stream()
                .filter(p -> p.getPrincipalType() != PrincipalType.PUBLIC)
                .map(p -> toPermissionResponse(p, false, null, null, null))
                .collect(Collectors.toList());

        List<PermissionResponse> inheritedResponses = includeInherited
                ? collectInheritedForDocument(document, allDirectPermissions)
                : List.of();

        PermissionEntityContext context = PermissionEntityContext.builder()
                .id(document.getId())
                .type(EntityType.DOCUMENT)
                .name(document.getTitle())
                .visibility(document.getVisibility())
                .inheritPermissions(document.getFolder() != null)
                .breadcrumbs(buildDocumentBreadcrumbs(document))
                .build();

        PermissionPrincipalResponse owner = principalDirectoryService.resolveOwner(document.getOwnerId());

        return PermissionListResponse.builder()
                .entity(context)
                .owner(owner)
                .direct(directResponses)
                .inherited(inheritedResponses)
                .linkSharing(linkSharing)
                .build();
    }

    private PermissionListResponse buildFolderPermissions(UUID folderId, boolean includeInherited) {
        Folder folder = folderRepository.findById(folderId)
                .orElseThrow(() -> new ResourceNotFoundException("Folder not found"));

        List<Permission> allDirectPermissions = permissionRepository.findByEntityTypeAndEntityId(EntityType.FOLDER,
                folderId);

        PermissionResponse linkSharing = extractLinkSharing(allDirectPermissions);
        List<PermissionResponse> directResponses = allDirectPermissions.stream()
                .filter(p -> p.getPrincipalType() != PrincipalType.PUBLIC)
                .map(p -> toPermissionResponse(p, false, null, null, null))
                .collect(Collectors.toList());

        List<PermissionResponse> inheritedResponses = includeInherited
                ? collectInheritedForFolder(folder, allDirectPermissions)
                : List.of();

        PermissionEntityContext context = PermissionEntityContext.builder()
                .id(folder.getId())
                .type(EntityType.FOLDER)
                .name(folder.getName())
                .visibility(folder.getVisibility())
                .inheritPermissions(folder.getInheritPermissions() == null || folder.getInheritPermissions())
                .breadcrumbs(buildFolderBreadcrumbs(folder))
                .build();

        PermissionPrincipalResponse owner = principalDirectoryService.resolveOwner(folder.getOwnerId());

        return PermissionListResponse.builder()
                .entity(context)
                .owner(owner)
                .direct(directResponses)
                .inherited(inheritedResponses)
                .linkSharing(linkSharing)
                .build();
    }

    private PermissionResponse extractLinkSharing(List<Permission> permissions) {
        return permissions.stream()
                .filter(permission -> permission.getPrincipalType() == PrincipalType.PUBLIC)
                .findFirst()
                .map(permission -> toPermissionResponse(permission, false, null, null, null))
                .orElse(null);
    }

    private List<PermissionResponse> collectInheritedForDocument(Document document,
            List<Permission> directPermissions) {
        Folder folder = document.getFolder();
        if (folder == null) {
            return List.of();
        }

        Set<String> excludedPrincipals = directPermissions.stream()
                .map(this::buildPrincipalKey)
                .collect(Collectors.toCollection(HashSet::new));

        List<PermissionResponse> inheritedResponses = new ArrayList<>();
        Folder current = folder;
        int depth = 0;
        while (current != null && depth < MAX_INHERITANCE_DEPTH) {
            List<Permission> permissions = permissionRepository.findByEntityTypeAndEntityId(EntityType.FOLDER,
                    current.getId());
            String sourceName = current.getName();

            for (Permission permission : permissions) {
                String key = buildPrincipalKey(permission);
                if (excludedPrincipals.contains(key)) {
                    continue;
                }
                excludedPrincipals.add(key);
                inheritedResponses.add(
                        toPermissionResponse(permission, true, EntityType.FOLDER, current.getId(), sourceName));
            }

            Boolean inheritParent = current.getInheritPermissions();
            if (inheritParent != null && !inheritParent) {
                break;
            }

            current = current.getParent();
            depth++;
        }

        if (depth >= MAX_INHERITANCE_DEPTH) {
            log.warn("Inheritance depth truncated for document {}. Check folder hierarchy for cycles.",
                    document.getId());
        }

        return inheritedResponses;
    }

    private List<PermissionResponse> collectInheritedForFolder(Folder folder, List<Permission> directPermissions) {
        if (folder.getInheritPermissions() != null && !folder.getInheritPermissions()) {
            return List.of();
        }

        Set<String> excludedPrincipals = directPermissions.stream()
                .map(this::buildPrincipalKey)
                .collect(Collectors.toCollection(HashSet::new));

        List<PermissionResponse> inheritedResponses = new ArrayList<>();
        Folder current = folder.getParent();
        int depth = 0;
        while (current != null && depth < MAX_INHERITANCE_DEPTH) {
            List<Permission> permissions = permissionRepository.findByEntityTypeAndEntityId(EntityType.FOLDER,
                    current.getId());
            String sourceName = current.getName();

            for (Permission permission : permissions) {
                String key = buildPrincipalKey(permission);
                if (excludedPrincipals.contains(key)) {
                    continue;
                }
                excludedPrincipals.add(key);
                inheritedResponses.add(
                        toPermissionResponse(permission, true, EntityType.FOLDER, current.getId(), sourceName));
            }

            Boolean inheritParent = current.getInheritPermissions();
            if (inheritParent != null && !inheritParent) {
                break;
            }

            current = current.getParent();
            depth++;
        }

        if (depth >= MAX_INHERITANCE_DEPTH) {
            log.warn("Inheritance depth truncated for folder {}. Check folder hierarchy for cycles.", folder.getId());
        }

        return inheritedResponses;
    }

    private List<PermissionBreadcrumb> buildDocumentBreadcrumbs(Document document) {
        Folder folder = document.getFolder();
        if (folder == null) {
            return List.of();
        }
        return buildFolderBreadcrumbs(folder);
    }

    private List<PermissionBreadcrumb> buildFolderBreadcrumbs(Folder folder) {
        List<FolderHierarchy> hierarchies = folderHierarchyRepository.findByDescendant_Id(folder.getId());
        return hierarchies.stream()
                .sorted(Comparator.comparingInt(relation -> relation.getDepth() == null ? 0 : relation.getDepth()))
                .map(relation -> PermissionBreadcrumb.builder()
                        .id(relation.getAncestor().getId())
                        .name(relation.getAncestor().getName())
                        .type(EntityType.FOLDER)
                        .build())
                .collect(Collectors.toList());
    }

    private PermissionResponse toPermissionResponse(
            Permission permission,
            boolean inherited,
            EntityType inheritedFromType,
            UUID inheritedFromId,
            String inheritedFromName) {

        PermissionRights rights = permissionMapper.toRights(permission.getRights());
        AccessRole role = rights.resolveRole();

        PermissionPrincipalResponse principal = principalDirectoryService.resolve(permission.getPrincipalType(),
                permission.getPrincipalId());
        PermissionPrincipalResponse grantor = principalDirectoryService.resolveUserByString(permission.getGrantorId());
        String shareToken = null;
        boolean active = permission.getExpiredAt() == null || permission.getExpiredAt().isAfter(Instant.now());
        if (permission.getPrincipalType() == PrincipalType.PUBLIC
                && permission.getShareTokenId() != null
                && permission.getLinkRevokedAt() == null
                && active) {
            shareToken = shareLinkService.issueToken(permission);
        }

        return permissionMapper.toResponse(
                permission,
                rights,
                role,
                principal,
                grantor,
                inherited,
                inheritedFromType,
                inheritedFromId,
                inheritedFromName,
                shareToken);
    }

    private String buildPrincipalKey(Permission permission) {
        String principalId = permission.getPrincipalId();
        String idPart = principalId != null ? principalId : "nil";
        return permission.getPrincipalType().name() + ":" + idPart;
    }

    private EntityDescriptor loadEntityDescriptor(EntityType entityType, UUID entityId) {
        return switch (entityType) {
            case DOCUMENT -> {
                Document document = documentRepository.findById(entityId)
                        .orElseThrow(() -> new ResourceNotFoundException("Document not found"));
                yield new EntityDescriptor(document, null);
            }
            case FOLDER -> {
                Folder folder = folderRepository.findById(entityId)
                        .orElseThrow(() -> new ResourceNotFoundException("Folder not found"));
                yield new EntityDescriptor(null, folder);
            }
            default -> throw new IllegalArgumentException("Unsupported entity type: " + entityType);
        };
    }

    private void updateVisibility(EntityDescriptor descriptor) {
        EntityType entityType = descriptor.entityType();
        UUID entityId = descriptor.entityId();

        List<Permission> permissions = permissionRepository.findByEntityTypeAndEntityId(entityType, entityId);
        boolean hasPublicShare = permissions.stream().anyMatch(p -> p.getPrincipalType() == PrincipalType.PUBLIC);
        boolean hasDirectShare = permissions.stream().anyMatch(p -> p.getPrincipalType() != PrincipalType.PUBLIC);

        VisibilityType targetVisibility = hasPublicShare
                ? VisibilityType.PUBLIC
                : hasDirectShare ? VisibilityType.SHARED : VisibilityType.PRIVATE;

        switch (entityType) {
            case DOCUMENT -> {
                Document document = descriptor.document();
                if (document.getVisibility() != targetVisibility) {
                    document.setVisibility(targetVisibility);
                    documentRepository.save(document);
                }
            }
            case FOLDER -> {
                Folder folder = descriptor.folder();
                if (folder.getVisibility() != targetVisibility) {
                    folder.setVisibility(targetVisibility);
                    folderRepository.save(folder);
                }
            }
            default ->
                throw new IllegalArgumentException("Unsupported entity type for visibility update: " + entityType);
        }
    }

    private record EntityDescriptor(Document document, Folder folder) {
        EntityType entityType() {
            return document != null ? EntityType.DOCUMENT : EntityType.FOLDER;
        }

        UUID entityId() {
            return document != null ? document.getId() : folder.getId();
        }

        String ownerId() {
            return document != null ? document.getOwnerId() : folder.getOwnerId();
        }
    }

    private PermissionRights deriveRights(AccessRole role, PermissionRights override) {
        if (role == null || role == AccessRole.CUSTOM) {
            return override != null ? override : new PermissionRights();
        }
        return PermissionRights.ofRole(role);
    }

    private void assertGrantorCanManage(EntityDescriptor descriptor, String grantorId) {
        if (!StringUtils.hasText(grantorId)) {
            throw new AuthorizationException("Grantor is required to modify permissions.");
        }
        if (grantorId.equals(descriptor.ownerId())) {
            return;
        }
        PermissionRights rights = resolveEffectiveRights(descriptor, grantorId);
        if (rights != null && rights.isCanManageAccess()) {
            return;
        }
        throw new AuthorizationException("Bạn không có quyền quản lý phân quyền trên tài nguyên này.");
    }

    private PermissionRights resolveEffectiveRights(EntityDescriptor descriptor, String userId) {
        if (!StringUtils.hasText(userId)) {
            return null;
        }
        return switch (descriptor.entityType()) {
            case DOCUMENT -> resolveRightsForDocument(descriptor.document(), userId);
            case FOLDER -> resolveRightsForFolder(descriptor.folder(), userId, new HashSet<>());
            default -> null;
        };
    }

    private PermissionRights resolveRightsForDocument(Document document, String userId) {
        List<Permission> permissions = permissionRepository.findByEntityTypeAndEntityId(EntityType.DOCUMENT,
                document.getId());
        PermissionRights rights = rightsForUser(permissions, userId);
        if (rights != null) {
            return rights;
        }
        Folder folder = document.getFolder();
        if (folder != null) {
            return resolveRightsForFolder(folder, userId, new HashSet<>());
        }
        return null;
    }

    private PermissionRights resolveRightsForFolder(Folder folder, String userId, Set<UUID> visited) {
        if (folder == null || visited.contains(folder.getId())) {
            return null;
        }
        visited.add(folder.getId());

        List<Permission> permissions = permissionRepository.findByEntityTypeAndEntityId(EntityType.FOLDER,
                folder.getId());
        PermissionRights rights = rightsForUser(permissions, userId);
        if (rights != null) {
            return rights;
        }

        Boolean inherit = folder.getInheritPermissions();
        if (inherit != null && !inherit) {
            return null;
        }

        Folder parent = folder.getParent();
        if (parent != null) {
            return resolveRightsForFolder(parent, userId, visited);
        }
        return null;
    }

    private PermissionRights rightsForUser(List<Permission> permissions, String userId) {
        return permissions.stream()
                .filter(p -> p.getPrincipalType() == PrincipalType.USER && userId.equals(p.getPrincipalId()))
                .findFirst()
                .map(p -> permissionMapper.toRights(p.getRights()))
                .orElse(null);
    }
}
