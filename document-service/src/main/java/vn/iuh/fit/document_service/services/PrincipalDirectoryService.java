package vn.iuh.fit.document_service.services;

import java.util.List;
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
                    .displayName("Anyone with the link")
                    .active(true)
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
                .displayName(principalType.name() + (principalKey != null ? " • " + principalKey : ""))
                .active(true)
                .build();
    }

    public PermissionPrincipalResponse resolveUserByString(String userId) {
        if (userId == null || userId.isBlank()) {
            return PermissionPrincipalResponse.builder()
                    .type(PrincipalType.USER)
                    .id(null)
                    .displayName("Unknown user")
                    .active(false)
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
                        .displayName(response.getFullName().isBlank() ? response.getUsername() : response.getFullName())
                        .email(response.getEmail())
                        .organization(response.getOrganization())
                        .active(response.getEnabled())
                        .build();
            }
        } catch (Exception ex) {
            log.warn("Unable to resolve user information for id={}", userId, ex);
        }

        return PermissionPrincipalResponse.builder()
                .type(PrincipalType.USER)
                .id(userId)
                .displayName(userId)
                .active(false)
                .build();
    }

    public PermissionPrincipalResponse resolveOwner(String ownerId) {
        return resolveUserByString(ownerId);
    }

    public List<PermissionPrincipalResponse> searchUsers(String keyword, int page, int size) {
        int safePage = page <= 0 ? 1 : page;
        int safeSize = size <= 0 ? 8 : Math.min(size, 50);

        SearchUsersRequest request = SearchUsersRequest.newBuilder()
                .setKeyword(keyword == null ? "" : keyword)
                .setPage(safePage)
                .setSize(safeSize)
                .build();

        try {
            SearchUsersResponse response = userServiceGrpcClient.searchUsers(request);
            return response.getUsersList().stream()
                    .map(this::mapToPrincipal)
                    .toList();
        } catch (Exception ex) {
            log.error("Search users failed for keyword={}", keyword, ex);
            return List.of();
        }
    }

    private PermissionPrincipalResponse mapToPrincipal(UserSummary summary) {
        String displayName = StringUtils.hasText(summary.getFullName())
                ? summary.getFullName()
                : summary.getUsername();

        return PermissionPrincipalResponse.builder()
                .type(PrincipalType.USER)
                .id(summary.getId())
                .displayName(displayName)
                .email(summary.getEmail())
                .organization(summary.getOrganization())
                .active(summary.getEnabled())
                .build();
    }
}

