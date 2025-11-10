package vn.iuh.fit.document_service.mappers;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.Instant;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import vn.iuh.fit.document_service.dtos.permission.PermissionRights;
import vn.iuh.fit.document_service.dtos.permission.response.PermissionPrincipalResponse;
import vn.iuh.fit.document_service.dtos.permission.response.PermissionResponse;
import vn.iuh.fit.document_service.entity.Permission;
import vn.iuh.fit.document_service.enums.AccessRole;
import vn.iuh.fit.document_service.enums.EntityType;
import vn.iuh.fit.document_service.enums.PrincipalType;

@Component
@RequiredArgsConstructor
public class PermissionMapper {

    private final ObjectMapper objectMapper;
    @Value("${document-service.sharing.share-base-url:}")
    private String shareBaseUrl;

    public PermissionRights toRights(JsonNode node) {
        if (node == null || node.isNull()) {
            return new PermissionRights();
        }
        try {
            return objectMapper.treeToValue(node, PermissionRights.class);
        } catch (JsonProcessingException e) {
            throw new IllegalArgumentException("Unable to deserialize permission rights", e);
        }
    }

    public JsonNode toJsonNode(PermissionRights rights) {
        return objectMapper.valueToTree(rights != null ? rights : new PermissionRights());
    }

    public PermissionResponse toResponse(
            Permission permission,
            PermissionRights rights,
            AccessRole role,
            PermissionPrincipalResponse principal,
            PermissionPrincipalResponse grantor,
            boolean inherited,
            EntityType inheritedFromType,
            UUID inheritedFromId,
            String inheritedFromName,
            String shareToken) {

        PermissionRights effectiveRights = rights != null ? rights : new PermissionRights();
        AccessRole resolvedRole = role != null ? role : effectiveRights.resolveRole();
        boolean active = permission.getExpiredAt() == null || permission.getExpiredAt().isAfter(Instant.now());

        boolean linkSharing = permission.getPrincipalType() == PrincipalType.PUBLIC;
        String shareUrl = linkSharing ? buildShareUrl(shareToken) : null;

        return PermissionResponse.builder()
                .id(permission.getId())
                .entityType(permission.getEntityType())
                .entityId(permission.getEntityId())
                .principal(principal)
                .accessRole(resolvedRole)
                .rights(effectiveRights)
                .inherited(inherited)
                .inheritedFromType(inheritedFromType)
                .inheritedFromId(inheritedFromId)
                .inheritedFromName(inheritedFromName)
                .linkCreatedAt(permission.getLinkCreatedAt())
                .linkRevokedAt(permission.getLinkRevokedAt())
                .grantorId(permission.getGrantorId())
                .grantorDisplayName(grantor != null ? grantor.getDisplayName() : null)
                .grantedAt(permission.getGrantedAt())
                .expiredAt(permission.getExpiredAt())
                .active(active)
                .linkSharing(linkSharing)
                .shareToken(shareToken)
                .shareUrl(shareUrl)
                .build();
    }

    private String buildShareUrl(String shareToken) {
        if (!StringUtils.hasText(shareToken)) {
            return null;
        }
        if (StringUtils.hasText(shareBaseUrl)) {
            return shareBaseUrl.endsWith("/")
                    ? shareBaseUrl + shareToken
                    : shareBaseUrl + "/" + shareToken;
        }
        return shareToken;
    }
}
