package vn.iuh.fit.document_service.dtos.permission;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import vn.iuh.fit.document_service.enums.AccessRole;

/**
 * Canonical representation of the fine-grained rights that can be applied to
 * any shareable entity. This structure is persisted as JSONB in PostgreSQL.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PermissionRights {
    @Builder.Default
    private boolean canView = true;
    @Builder.Default
    private boolean canComment = false;
    @Builder.Default
    private boolean canEdit = false;
    @Builder.Default
    private boolean canDownload = true;
    @Builder.Default
    private boolean canShare = false;
    @Builder.Default
    private boolean canManageAccess = false;

    public static PermissionRights ofRole(AccessRole role) {
        return switch (role) {
            case OWNER -> PermissionRights.builder()
                    .canView(true)
                    .canComment(true)
                    .canEdit(true)
                    .canDownload(true)
                    .canShare(true)
                    .canManageAccess(true)
                    .build();
            case EDITOR -> PermissionRights.builder()
                    .canView(true)
                    .canComment(true)
                    .canEdit(true)
                    .canDownload(true)
                    .canShare(true)
                    .canManageAccess(false)
                    .build();
            case COMMENTER -> PermissionRights.builder()
                    .canView(true)
                    .canComment(true)
                    .canEdit(false)
                    .canDownload(true)
                    .canShare(false)
                    .canManageAccess(false)
                    .build();
            case VIEWER -> PermissionRights.builder()
                    .canView(true)
                    .canComment(false)
                    .canEdit(false)
                    .canDownload(true)
                    .canShare(false)
                    .canManageAccess(false)
                    .build();
            case VIEWER_NO_DOWNLOAD -> PermissionRights.builder()
                    .canView(true)
                    .canComment(false)
                    .canEdit(false)
                    .canDownload(false)
                    .canShare(false)
                    .canManageAccess(false)
                    .build();
            case CUSTOM -> new PermissionRights();
        };
    }

    public static PermissionRights merge(AccessRole role, PermissionRights override) {
        if (role != AccessRole.CUSTOM) {
            return ofRole(role);
        }
        return override != null ? override : new PermissionRights();
    }

    public AccessRole resolveRole() {
        if (equals(ofRole(AccessRole.OWNER))) {
            return AccessRole.OWNER;
        }
        if (equals(ofRole(AccessRole.EDITOR))) {
            return AccessRole.EDITOR;
        }
        if (equals(ofRole(AccessRole.COMMENTER))) {
            return AccessRole.COMMENTER;
        }
        if (equals(ofRole(AccessRole.VIEWER))) {
            return AccessRole.VIEWER;
        }
        if (equals(ofRole(AccessRole.VIEWER_NO_DOWNLOAD))) {
            return AccessRole.VIEWER_NO_DOWNLOAD;
        }
        return AccessRole.CUSTOM;
    }
}

