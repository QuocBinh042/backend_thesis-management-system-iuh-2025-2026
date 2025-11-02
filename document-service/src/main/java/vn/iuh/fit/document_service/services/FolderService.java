package vn.iuh.fit.document_service.services;

import java.util.UUID;

import vn.iuh.fit.document_service.dtos.folder.request.FolderCreateRequest;
import vn.iuh.fit.document_service.dtos.folder.response.FolderCreateResponse;
import vn.iuh.fit.document_service.dtos.folder.response.FolderGetByIdResponse;

public interface FolderService {
    FolderCreateResponse createFolder(FolderCreateRequest request);

    FolderGetByIdResponse getFolderById(UUID id, boolean includeDescendants);

    FolderCreateResponse renameFolder(UUID id, String newName);

    void deleteFolder(UUID id, String actorId);

    FolderCreateResponse restoreFolder(UUID id);

    void purgeFolder(UUID id);
}
