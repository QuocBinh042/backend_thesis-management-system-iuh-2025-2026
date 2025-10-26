package vn.iuh.fit.document_service.services.Impl;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import org.springframework.data.rest.webmvc.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import vn.iuh.fit.document_service.dtos.document_tag.request.DocumentTagAssignRequest;
import vn.iuh.fit.document_service.dtos.document_tag.request.DocumentTagRequest;
import vn.iuh.fit.document_service.dtos.document_tag.response.DocumentTagResponse;
import vn.iuh.fit.document_service.entity.Document;
import vn.iuh.fit.document_service.entity.DocumentTag;
import vn.iuh.fit.document_service.entity.DocumentTagId;
import vn.iuh.fit.document_service.entity.Tag;
import vn.iuh.fit.document_service.mappers.DocumentTagMapper;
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
    private final DocumentTagMapper documentTagMapper;

    @Override
    @Transactional
    public DocumentTagResponse assignTag(DocumentTagRequest request) {
        Document document = documentRepository.findById(request.getDocumentId())
                .orElseThrow(() -> new ResourceNotFoundException("Document not found"));
        Tag tag = tagRepository.findById(request.getTagId())
                .orElseThrow(() -> new ResourceNotFoundException("Tag not found"));

        if (documentTagRepository.existsById(new DocumentTagId(request.getDocumentId(), request.getTagId()))) {
            throw new RuntimeException("Tag already assigned to this document");
        }

        DocumentTagId id = new DocumentTagId(document.getId(), tag.getId());

        DocumentTag documentTag = new DocumentTag();
        documentTag.setId(id);
        documentTag.setDocument(document);
        documentTag.setTag(tag);
        documentTag.setAppliedBy(request.getAppliedBy());
        documentTag.setAppliedAt(Instant.now());

        documentTagRepository.save(documentTag);

        return documentTagMapper.toResponse(documentTag);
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