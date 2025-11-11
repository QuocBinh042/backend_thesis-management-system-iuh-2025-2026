package vn.iuh.fit.document_service.services;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import vn.iuh.fit.document_service.dtos.permission.response.PermissionPrincipalResponse;
import vn.iuh.fit.document_service.enums.PrincipalType;
import vn.iuh.fit.document_service.services.grpc.client.UserServiceGrpcClient;
import vn.iuh.grpc.FetcherUserByIdRequest;
import vn.iuh.grpc.FetcherUserByIdResponse;
import vn.iuh.grpc.SearchUsersRequest;
import vn.iuh.grpc.SearchUsersResponse;
import vn.iuh.grpc.UserSummary;

@Service
@RequiredArgsConstructor
@Slf4j
public class PrincipalDirectoryService {

    private final UserServiceGrpcClient userServiceGrpcClient;

    public PermissionPrincipalResponse resolve(PrincipalType principalType, String principalId) {
        if (principalType == PrincipalType.PUBLIC) {
            return PermissionPrincipalResponse.builder()
                    .type(PrincipalType.PUBLIC)
                    .id(null)
                    .fullName("Anyone with the link")
                    .build();
        }

        String principalKey = principalId;

        if (principalType == PrincipalType.USER && principalKey != null) {
            return resolveUserByString(principalKey);
        }

        // For ROLE/GROUP we currently surface the identifier directly
        return PermissionPrincipalResponse.builder()
                .type(principalType)
                .id(principalKey)
                .fullName(principalType.name() + (principalKey != null ? " • " + principalKey : ""))
                .build();
    }

    public PermissionPrincipalResponse resolveUserByString(String userId) {
        if (userId == null || userId.isBlank()) {
            return PermissionPrincipalResponse.builder()
                    .type(PrincipalType.USER)
                    .id(null)
                    .build();
        }

        try {
            FetcherUserByIdResponse response = userServiceGrpcClient.getUserById(
                    FetcherUserByIdRequest.newBuilder()
                            .setId(userId)
                            .build());

            if (response != null && !response.getId().isBlank()) {
                return PermissionPrincipalResponse.builder()
                        .type(PrincipalType.USER)
                        .id(response.getId())
                        .email(response.getEmail())
                        .fullName(resolveDisplayName(response.getFullName(), response.getUsername()))
                        .build();
            }
        } catch (Exception ex) {
            log.warn("Unable to resolve user information for id={}", userId, ex);
        }

        return PermissionPrincipalResponse.builder()
                .type(PrincipalType.USER)
                .id(userId)
                .fullName(userId)
                .build();
    }

    public PermissionPrincipalResponse resolveOwner(String ownerId) {
        return resolveUserByString(ownerId);
    }

    public PermissionPrincipalResponse findUserByEmail(String email) {
        if (!StringUtils.hasText(email)) {
            return null;
        }

        String trimmedEmail = email.trim();
        SearchUsersRequest request = SearchUsersRequest.newBuilder()
                .setEmail(trimmedEmail)
                .build();

        try {
            SearchUsersResponse response = userServiceGrpcClient.searchUsers(request);
            return response.getUsersList().stream()
                    .findFirst()
                    .map(this::mapToPrincipal)
                    .orElse(null);
        } catch (Exception ex) {
            log.error("Search user failed for email={}", email, ex);
            return null;
        }
    }

    private PermissionPrincipalResponse mapToPrincipal(UserSummary summary) {
        String fullName = resolveDisplayName(summary.getFullName(), summary.getUsername());
        return PermissionPrincipalResponse.builder()
                .type(PrincipalType.USER)
                .id(summary.getId())
                .email(summary.getEmail())
                .fullName(fullName)
                .build();
    }

    private String resolveDisplayName(String preferred, String fallback) {
        if (StringUtils.hasText(preferred)) {
            return preferred;
        }
        if (StringUtils.hasText(fallback)) {
            return fallback;
        }
        return "";
    }
}
