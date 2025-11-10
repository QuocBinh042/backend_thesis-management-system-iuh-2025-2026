package vn.iuh.fit.document_service.dtos.permission.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotNull;
import java.time.Instant;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import vn.iuh.fit.document_service.dtos.permission.PermissionRights;
import vn.iuh.fit.document_service.enums.AccessRole;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PermissionUpdateRequest {
    @NotNull
    private AccessRole accessRole;

    @Valid
    private PermissionRights rights;

    private Instant expiredAt;

    @Builder.Default
    private boolean removeExpiration = false;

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

