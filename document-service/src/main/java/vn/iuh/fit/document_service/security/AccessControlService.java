package vn.iuh.fit.document_service.security;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import java.time.Duration;
import java.util.Objects;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import vn.iuh.fit.document_service.dtos.permission.PermissionRights;
import vn.iuh.fit.document_service.entity.Document;
import vn.iuh.fit.document_service.entity.Folder;
import vn.iuh.fit.document_service.enums.EntityType;
import vn.iuh.fit.document_service.enums.VisibilityType;
import vn.iuh.fit.document_service.exceptions.AuthorizationException;
import vn.iuh.fit.document_service.services.PermissionService;
import vn.iuh.fit.document_service.services.grpc.client.UserServiceGrpcClient;
import vn.iuh.grpc.FetcherUserByIdRequest;
import vn.iuh.grpc.FetcherUserByIdResponse;

@Service
@RequiredArgsConstructor
public class AccessControlService {
    private final PermissionService permissionService;
    private final UserServiceGrpcClient userServiceGrpcClient;

    private final Cache<String, Boolean> nonStudentCache = Caffeine.newBuilder()
            .maximumSize(5_000)
            .expireAfterWrite(Duration.ofMinutes(10))
            .build();

    public void assertCanViewDocument(Document document, String userId) {
        if (!canViewDocument(document, userId)) {
            throw new AuthorizationException("Bạn không có quyền xem tài liệu này.");
        }
    }

    public void assertCanModifyDocument(Document document, String userId) {
        if (!canModifyDocument(document, userId)) {
            throw new AuthorizationException("Bạn không có quyền chỉnh sửa tài liệu này.");
        }
    }

    public void assertCanManageDocument(Document document, String userId) {
        if (!canManageDocument(document, userId)) {
            throw new AuthorizationException("Bạn không có quyền quản lý tài liệu này.");
        }
    }

    public void assertCanViewFolder(Folder folder, String userId) {
        if (!canViewFolder(folder, userId)) {
            throw new AuthorizationException("Bạn không có quyền truy cập vào thư mục này.");
        }
    }

    public void assertCanModifyFolder(Folder folder, String userId) {
        if (!canModifyFolder(folder, userId)) {
            throw new AuthorizationException("Bạn không có quyền chỉnh sửa thư mục này.");
        }
    }

    public void assertCanManageFolder(Folder folder, String userId) {
        if (!canManageFolder(folder, userId)) {
            throw new AuthorizationException("Bạn không có quyền quản lý thư mục này.");
        }
    }

    public boolean canViewDocument(Document document, String userId) {
        if (document == null) {
            return false;
        }
        if (isOwner(document.getOwnerId(), userId)) {
            return true;
        }
        if (isSharedVisibility(document.getVisibility()) && isEligibleForSharedVisibility(userId)) {
            return true;
        }
        Folder folder = document.getFolder();
        if (folder != null && isSharedVisibility(folder.getVisibility()) && isEligibleForSharedVisibility(userId)) {
            return true;
        }
        if (isPublic(document.getVisibility())) {
            return true;
        }
        PermissionRights rights = rightsForDocument(document, userId);
        return rights != null && rights.isCanView();
    }

    public boolean canModifyDocument(Document document, String userId) {
        if (document == null) {
            return false;
        }
        if (isOwner(document.getOwnerId(), userId)) {
            return true;
        }
        PermissionRights rights = rightsForDocument(document, userId);
        return rights != null && (rights.isCanEdit() || rights.isCanManageAccess());
    }

    public boolean canManageDocument(Document document, String userId) {
        if (document == null) {
            return false;
        }
        if (isOwner(document.getOwnerId(), userId)) {
            return true;
        }
        PermissionRights rights = rightsForDocument(document, userId);
        return rights != null && rights.isCanManageAccess();
    }

    public boolean canViewFolder(Folder folder, String userId) {
        if (folder == null) {
            return false;
        }
        if (isOwner(folder.getOwnerId(), userId)) {
            return true;
        }
        if (isSharedVisibility(folder.getVisibility()) && isEligibleForSharedVisibility(userId)) {
            return true;
        }
        if (isPublic(folder.getVisibility())) {
            return true;
        }
        PermissionRights rights = rightsForFolder(folder, userId);
        return rights != null && rights.isCanView();
    }

    public boolean canModifyFolder(Folder folder, String userId) {
        if (folder == null) {
            return false;
        }
        if (isOwner(folder.getOwnerId(), userId)) {
            return true;
        }
        PermissionRights rights = rightsForFolder(folder, userId);
        return rights != null && (rights.isCanEdit() || rights.isCanManageAccess());
    }

    public boolean canManageFolder(Folder folder, String userId) {
        if (folder == null) {
            return false;
        }
        if (isOwner(folder.getOwnerId(), userId)) {
            return true;
        }
        PermissionRights rights = rightsForFolder(folder, userId);
        return rights != null && rights.isCanManageAccess();
    }

    private PermissionRights rightsForDocument(Document document, String userId) {
        if (document == null || !StringUtils.hasText(userId)) {
            return null;
        }
        return permissionService.resolveEffectiveRights(EntityType.DOCUMENT, document.getId(), userId);
    }

    private PermissionRights rightsForFolder(Folder folder, String userId) {
        if (folder == null || !StringUtils.hasText(userId)) {
            return null;
        }
        return permissionService.resolveEffectiveRights(EntityType.FOLDER, folder.getId(), userId);
    }

    private boolean isOwner(String ownerId, String userId) {
        return StringUtils.hasText(ownerId) && StringUtils.hasText(userId) && Objects.equals(ownerId, userId);
    }

    private boolean isPublic(VisibilityType visibility) {
        return visibility == VisibilityType.PUBLIC;
    }

    private boolean isSharedVisibility(VisibilityType visibility) {
        return visibility == VisibilityType.SHARED;
    }

    private boolean isEligibleForSharedVisibility(String userId) {
        if (!StringUtils.hasText(userId)) {
            return false;
        }
        Boolean cached = nonStudentCache.getIfPresent(userId);
        if (cached != null) {
            return cached;
        }
        boolean eligible = fetchIsNonStudent(userId);
        nonStudentCache.put(userId, eligible);
        return eligible;
    }

    private boolean fetchIsNonStudent(String userId) {
        try {
            FetcherUserByIdResponse response = userServiceGrpcClient.getUserById(
                    FetcherUserByIdRequest.newBuilder().setId(userId).build());
            if (response == null || response.getRolesList().isEmpty()) {
                return true;
            }
            return response.getRolesList().stream()
                    .noneMatch(this::isStudentRole);
        } catch (Exception ex) {
            return false;
        }
    }

    private boolean isStudentRole(String role) {
        if (!StringUtils.hasText(role)) {
            return false;
        }
        String normalized = role.trim().toUpperCase();
        return normalized.contains("STUDENT");
    }
}

