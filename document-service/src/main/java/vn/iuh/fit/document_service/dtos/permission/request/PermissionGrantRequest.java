package vn.iuh.fit.document_service.dtos.permission.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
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
import vn.iuh.fit.document_service.enums.PrincipalType;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PermissionGrantRequest {
    @NotNull
    private EntityType entityType;

    @NotNull
    private UUID entityId;

    private UUID objectId;

    @NotNull
    private PrincipalType principalType;

    private String principalId;

    @NotNull
    private AccessRole accessRole;

    @Valid
    private PermissionRights rights;

    private Instant expiredAt;

    @NotBlank
    private String grantorId;

    @Builder.Default
    private boolean notifyPrincipal = false;

    @Builder.Default
    private boolean cascadeToChildren = false;

    @AssertTrue(message = "principalId is required unless principalType is PUBLIC")
    public boolean isPrincipalIdValid() {
        if (principalType == null) {
            return true;
        }
        if (principalType == PrincipalType.PUBLIC) {
            return true;
        }
        return principalId != null && !principalId.isBlank();
    }

    @AssertTrue(message = "Rights must be provided when accessRole is CUSTOM")
    public boolean isRightsValid() {
        if (accessRole == null) {
            return true;
        }
        if (accessRole == AccessRole.CUSTOM) {
            return rights != null;
        }
        return true;
    }
}
