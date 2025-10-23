package vn.iuh.fit.document_service.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import vn.iuh.fit.document_service.dtos.folder.request.FolderCreateRequest;
import vn.iuh.fit.document_service.dtos.folder.response.FolderCreateResponse;
import vn.iuh.fit.document_service.services.FolderService;

@RestController
@RequestMapping("/api/v1/folders")
@RequiredArgsConstructor
@Slf4j
public class FolderController {
    private final FolderService folderService;

    @PostMapping
    public ResponseEntity<FolderCreateResponse> createFolder(
            @Valid @RequestBody FolderCreateRequest request) {
        log.info("Received request to create folder: {}", request.getName());
        FolderCreateResponse response = folderService.createFolder(request);
        log.info("Folder created with ID: {}", response.getId());
        return ResponseEntity.ok(response);
    }
}
