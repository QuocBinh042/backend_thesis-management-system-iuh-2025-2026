package vn.iuh.fit.document_service.controller;

import java.util.List;
import java.util.UUID;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import vn.iuh.fit.document_service.dtos.folder.request.FolderCreateRequest;
import vn.iuh.fit.document_service.dtos.folder.request.FolderRenameRequest;
import vn.iuh.fit.document_service.dtos.folder.request.FolderMoveRequest;
import vn.iuh.fit.document_service.dtos.folder.response.FolderCreateResponse;
import vn.iuh.fit.document_service.dtos.folder.response.FolderGetByIdResponse;
import vn.iuh.fit.document_service.dtos.folder.response.FolderTreeNodeResponse;
import vn.iuh.fit.document_service.services.FolderService;
import vn.iuh.fit.document_service.security.RequestUserContext;

@RestController
@RequestMapping("/api/v1/folders")
@RequiredArgsConstructor
@Slf4j
public class FolderController {
    private final FolderService folderService;
    private final RequestUserContext userContext;

    @PostMapping
    public ResponseEntity<FolderCreateResponse> createFolder(
            @Valid @RequestBody FolderCreateRequest request) {
        log.info("Received request to create folder: {}", request.getName());
        request.setOwnerId(userContext.requireUserId());
        FolderCreateResponse response = folderService.createFolder(request);
        log.info("Folder created with ID: {}", response.getId());
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<FolderGetByIdResponse> getFolderById(
            @PathVariable("id") UUID id,
            @RequestParam(value = "includeDescendants", defaultValue = "false") boolean includeDescendants) {
        FolderGetByIdResponse response = folderService.getFolderById(id, includeDescendants);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/tree")
    public ResponseEntity<List<FolderTreeNodeResponse>> getFolderTree(
            @RequestParam(value = "parentId", required = false) UUID parentId) {
        List<FolderTreeNodeResponse> response = folderService.getFolderTree(parentId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/tree/full")
    public ResponseEntity<List<FolderGetByIdResponse>> getFullFolderTree(
            @RequestParam(value = "rootId", required = false) UUID rootId) {
        List<FolderGetByIdResponse> response = folderService.getFullTree(rootId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/root")
    public ResponseEntity<FolderGetByIdResponse> getUserRoot(
            @RequestParam(value = "includeDescendants", defaultValue = "false") boolean includeDescendants) {
        FolderGetByIdResponse response = folderService.getUserRoot(includeDescendants);
        return ResponseEntity.ok(response);
    }

    @PatchMapping("/{id}/rename")
    public ResponseEntity<FolderCreateResponse> renameFolder(
            @PathVariable("id") UUID id,
            @Valid @RequestBody FolderRenameRequest request) {
        FolderCreateResponse response = folderService.renameFolder(id, request.getNewName());
        return ResponseEntity.ok(response);
    }

    @PatchMapping("/{id}/move")
    public ResponseEntity<FolderCreateResponse> moveFolder(
            @PathVariable("id") UUID id,
            @RequestBody FolderMoveRequest request) {
        UUID targetParentId = request != null ? request.getTargetParentId() : null;
        FolderCreateResponse response = folderService.moveFolder(id, targetParentId);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> moveFolderToTrash(
            @PathVariable("id") UUID id) {
        folderService.deleteFolder(id, userContext.requireUserId());
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/restore")
    public ResponseEntity<FolderCreateResponse> restoreFolder(@PathVariable("id") UUID id) {
        FolderCreateResponse response = folderService.restoreFolder(id);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}/permanent")
    public ResponseEntity<Void> purgeFolder(@PathVariable("id") UUID id) {
        folderService.purgeFolder(id);
        return ResponseEntity.noContent().build();
    }

}
