package vn.iuh.fit.document_service.services;

import java.util.List;
import java.util.UUID;
import vn.iuh.fit.document_service.dtos.permission.PermissionRights;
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

    PermissionPrincipalResponse searchPrincipals(String email);

    PermissionResponse resolveShareLink(String token);

    PermissionRights resolveEffectiveRights(EntityType entityType, UUID entityId, String userId);
}
