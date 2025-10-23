package vn.iuh.fit.document_service.services;

import vn.iuh.fit.document_service.dtos.folder.request.FolderCreateRequest;
import vn.iuh.fit.document_service.dtos.folder.response.FolderCreateResponse;

public interface FolderService {
    FolderCreateResponse createFolder(FolderCreateRequest request);
}
