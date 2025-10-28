package vn.iuh.fit.document_service.services;

import java.util.List;
import java.util.UUID;

import vn.iuh.fit.document_service.dtos.document_tag.request.DocumentTagAssignRequest;
import vn.iuh.fit.document_service.dtos.document_tag.request.DocumentTagRequest;
import vn.iuh.fit.document_service.dtos.document_tag.response.DocumentTagResponse;
import vn.iuh.fit.document_service.entity.DocumentTag;

public interface DocumentTagService {
    DocumentTagResponse assignTag(DocumentTagRequest request);

    void unassignTag(DocumentTagAssignRequest request);

    List<DocumentTag> getTagsByDocumentId(UUID documentId);

    List<DocumentTag> getDocumentsByTagId(UUID tagId);
}
