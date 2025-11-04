package vn.iuh.fit.document_service.services;

import java.util.UUID;

import vn.iuh.fit.document_service.dtos.document.response.DocumentCreateResponse;
import vn.iuh.fit.document_service.dtos.document.response.DocumentResponse;
import vn.iuh.fit.document_service.dtos.document.response.DownloadFileResponse;
import vn.iuh.fit.document_service.dtos.document.resquest.DocumentCreateRequest;

public interface DocumentService {
    DocumentCreateResponse createDocument(DocumentCreateRequest request);

    DownloadFileResponse downloadDocument(UUID documentId);

    DownloadFileResponse downloadFolder(UUID folderId);

    DocumentResponse renameDocument(UUID documentId, String newName);

    DocumentResponse moveDocument(UUID documentId, UUID targetFolderId);

    void deleteDocument(UUID documentId, String actorId);

    DocumentResponse restoreDocument(UUID documentId);

    void purgeDocument(UUID documentId);
}
