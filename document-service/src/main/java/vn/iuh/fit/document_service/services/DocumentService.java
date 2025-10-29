package vn.iuh.fit.document_service.services;

import java.util.UUID;

import vn.iuh.fit.document_service.dtos.document.response.DocumentCreateResponse;
import vn.iuh.fit.document_service.dtos.document.response.DownloadFileResponse;
import vn.iuh.fit.document_service.dtos.document.resquest.DocumentCreateRequest;

public interface DocumentService {
    DocumentCreateResponse createDocument(DocumentCreateRequest request);

    DownloadFileResponse downloadDocument(UUID versionId);
}
