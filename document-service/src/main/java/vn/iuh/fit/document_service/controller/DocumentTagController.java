package vn.iuh.fit.document_service.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;
import vn.iuh.fit.document_service.dtos.document_tag.request.DocumentTagAssignRequest;
import vn.iuh.fit.document_service.dtos.document_tag.request.DocumentTagRequest;
import vn.iuh.fit.document_service.dtos.document_tag.response.DocumentTagResponse;
import vn.iuh.fit.document_service.repository.DocumentTagRepository;
import vn.iuh.fit.document_service.services.DocumentTagService;

@RestController
@RequestMapping("/api/v1/document-tags")
@RequiredArgsConstructor
public class DocumentTagController {

    private final DocumentTagRepository documentTagRepository;
    private final DocumentTagService documentTagService;

    @PostMapping("/assign")
    public ResponseEntity<DocumentTagResponse> assignTag(@RequestBody DocumentTagRequest request) {
        return ResponseEntity.ok(documentTagService.assignTag(request));
    }

    @DeleteMapping
    public ResponseEntity<?> unassignTag(@RequestBody DocumentTagAssignRequest req) {
        documentTagRepository.deleteByDocumentIdAndTagId(req.getDocumentId(), req.getTagId());
        return ResponseEntity.ok("Tag removed");
    }
}