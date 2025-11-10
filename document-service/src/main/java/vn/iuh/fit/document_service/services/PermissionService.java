package vn.iuh.fit.document_service.services;

import java.util.UUID;
import vn.iuh.fit.document_service.dtos.permission.request.PermissionGrantRequest;
import vn.iuh.fit.document_service.dtos.permission.request.PermissionUpdateRequest;
import vn.iuh.fit.document_service.dtos.permission.response.PermissionListResponse;
import vn.iuh.fit.document_service.dtos.permission.response.PermissionPrincipalResponse;
import vn.iuh.fit.document_service.dtos.permission.response.PermissionResponse;
import vn.iuh.fit.document_service.enums.EntityType;

public interface PermissionService {
    PermissionListResponse getPermissions(EntityType entityType, UUID entityId, boolean includeInherited);

    PermissionResponse grantPermission(PermissionGrantRequest request);

    PermissionResponse updatePermission(UUID permissionId, PermissionUpdateRequest request);

    void revokePermission(UUID permissionId);

    java.util.List<PermissionPrincipalResponse> searchPrincipals(String keyword, int page, int size);

    PermissionResponse resolveShareLink(String token);
}
