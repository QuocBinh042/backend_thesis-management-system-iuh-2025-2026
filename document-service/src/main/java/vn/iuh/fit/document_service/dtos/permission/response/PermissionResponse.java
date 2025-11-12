package vn.iuh.fit.document_service.dtos.permission.response;

import java.time.Instant;
import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import vn.iuh.fit.document_service.dtos.permission.PermissionRights;
import vn.iuh.fit.document_service.enums.AccessRole;
import vn.iuh.fit.document_service.enums.EntityType;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PermissionResponse {
    private UUID id;
    private EntityType entityType;
    private UUID entityId;
    private PermissionPrincipalResponse principal;
    private AccessRole accessRole;
    private PermissionRights rights;
    private boolean inherited;
    private EntityType inheritedFromType;
    private UUID inheritedFromId;
    private String inheritedFromName;
    private String shareToken;
    private String shareUrl;
    private Instant linkCreatedAt;
    private Instant linkRevokedAt;
    private String grantorId;
    private String grantorDisplayName;
    private Instant grantedAt;
    private Instant expiredAt;
    private boolean active;
    private boolean linkSharing;
}

