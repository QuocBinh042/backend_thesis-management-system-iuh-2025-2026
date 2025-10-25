package vn.iuh.fit.document_service.services.Impl;

import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import vn.iuh.fit.document_service.dtos.document_tag.request.DocumentTagAssignRequest;
import vn.iuh.fit.document_service.entity.Document;
import vn.iuh.fit.document_service.entity.DocumentTag;
import vn.iuh.fit.document_service.entity.DocumentTagId;
import vn.iuh.fit.document_service.entity.Tag;
import vn.iuh.fit.document_service.repository.DocumentRepository;
import vn.iuh.fit.document_service.repository.DocumentTagRepository;
import vn.iuh.fit.document_service.repository.TagRepository;
import vn.iuh.fit.document_service.services.DocumentTagService;

@Service
@RequiredArgsConstructor
@Transactional
public class DocumentTagServiceImpl implements DocumentTagService {

    private final DocumentTagRepository documentTagRepository;
    private final DocumentRepository documentRepository;
    private final TagRepository tagRepository;

    @Override
    public DocumentTag assignTag(DocumentTagAssignRequest request) {
        UUID documentId = request.getDocumentId();
        UUID tagId = request.getTagId();

        Document document = documentRepository.findById(documentId)
                .orElseThrow(() -> new IllegalArgumentException("Document not found: " + documentId));

        Tag tag = tagRepository.findById(tagId)
                .orElseThrow(() -> new IllegalArgumentException("Tag not found: " + tagId));

        DocumentTagId id = new DocumentTagId(documentId, tagId);

        if (documentTagRepository.existsById(id)) {
            throw new IllegalStateException("Tag already assigned to this document");
        }

        DocumentTag documentTag = DocumentTag.builder()
                .id(id)
                .document(document)
                .tag(tag)
                .appliedBy(request.getAppliedBy())
                .build();

        return documentTagRepository.save(documentTag);
    }

    @Override
    public void unassignTag(DocumentTagAssignRequest request) {
        if (!documentTagRepository.existsByDocumentIdAndTagId(
                request.getDocumentId(), request.getTagId())) {
            throw new IllegalStateException("Tag is not assigned to this document");
        }
        documentTagRepository.deleteByDocumentIdAndTagId(
                request.getDocumentId(), request.getTagId());
    }

    @Override
    @Transactional(readOnly = true)
    public List<DocumentTag> getTagsByDocumentId(UUID documentId) {
        return documentTagRepository.findByDocumentId(documentId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<DocumentTag> getDocumentsByTagId(UUID tagId) {
        return documentTagRepository.findByTagId(tagId);
    }
}