package vn.iuh.fit.document_service.controller;

import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import vn.iuh.fit.document_service.dtos.permission.request.PermissionGrantRequest;
import vn.iuh.fit.document_service.dtos.permission.request.PermissionUpdateRequest;
import vn.iuh.fit.document_service.dtos.permission.response.PermissionListResponse;
import vn.iuh.fit.document_service.dtos.permission.response.PermissionPrincipalResponse;
import vn.iuh.fit.document_service.dtos.permission.response.PermissionResponse;
import vn.iuh.fit.document_service.enums.EntityType;
import vn.iuh.fit.document_service.services.PermissionService;

@RequestMapping("/api/v1/documents/permissions")
@RequiredArgsConstructor
@RestController
@Slf4j
public class PermissionController {
    private final PermissionService permissionService;

    @GetMapping
    public ResponseEntity<PermissionListResponse> listPermissions(
            @RequestParam("entityType") EntityType entityType,
            @RequestParam("entityId") UUID entityId,
            @RequestParam(value = "includeInherited", defaultValue = "true") boolean includeInherited) {
        return ResponseEntity.ok(permissionService.getPermissions(entityType, entityId, includeInherited));
    }

    @GetMapping("/principals")
    public ResponseEntity<List<PermissionPrincipalResponse>> searchPrincipals(
            @RequestParam(value = "keyword", required = false) String keyword,
            @RequestParam(value = "page", defaultValue = "1") int page,
            @RequestParam(value = "size", defaultValue = "8") int size) {
        return ResponseEntity.ok(permissionService.searchPrincipals(keyword, page, size));
    }

    @PostMapping
    public ResponseEntity<PermissionResponse> grantPermission(
            @Valid @RequestBody PermissionGrantRequest request) {
        log.info("Granting permission: entityType={}, entityId={}, principalType={}, principalId={}",
                request.getEntityType(), request.getEntityId(), request.getPrincipalType(), request.getPrincipalId());
        return ResponseEntity.ok(permissionService.grantPermission(request));
    }

    @PatchMapping("/{permissionId}")
    public ResponseEntity<PermissionResponse> updatePermission(
            @PathVariable("permissionId") UUID permissionId,
            @Valid @RequestBody PermissionUpdateRequest request) {
        log.info("Updating permission {}", permissionId);
        return ResponseEntity.ok(permissionService.updatePermission(permissionId, request));
    }

    @DeleteMapping("/{permissionId}")
    public ResponseEntity<Void> revokePermission(@PathVariable("permissionId") UUID permissionId) {
        log.info("Revoking permission {}", permissionId);
        permissionService.revokePermission(permissionId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/links/resolve")
    public ResponseEntity<PermissionResponse> resolveShareLink(@RequestParam("token") String token) {
        return ResponseEntity.ok(permissionService.resolveShareLink(token));
    }
}
