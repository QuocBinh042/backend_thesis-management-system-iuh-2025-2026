package vn.iuh.fit.document_service.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;
import vn.iuh.fit.document_service.dtos.document_tag.request.DocumentTagAssignRequest;
import vn.iuh.fit.document_service.entity.DocumentTag;
import vn.iuh.fit.document_service.entity.DocumentTagId;
import vn.iuh.fit.document_service.repository.DocumentTagRepository;

@RestController
@RequestMapping("/api/v1/document-tags")
@RequiredArgsConstructor
public class DocumentTagController {

    private final DocumentTagRepository documentTagRepository;

    @PostMapping
    public ResponseEntity<?> assignTag(@RequestBody DocumentTagAssignRequest req) {
        DocumentTagId id = new DocumentTagId(req.getDocumentId(), req.getTagId());
        if (documentTagRepository.existsById(id)) {
            return ResponseEntity.badRequest().body("Tag already assigned");
        }
        DocumentTag tag = DocumentTag.builder()
                .id(id)
                .appliedBy(req.getAppliedBy())
                .build();
        documentTagRepository.save(tag);
        return ResponseEntity.ok("Tag assigned");
    }

    @DeleteMapping
    public ResponseEntity<?> unassignTag(@RequestBody DocumentTagAssignRequest req) {
        documentTagRepository.deleteByDocumentIdAndTagId(req.getDocumentId(), req.getTagId());
        return ResponseEntity.ok("Tag removed");
    }
}