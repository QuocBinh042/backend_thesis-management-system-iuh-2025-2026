package vn.iuh.fit.document_service.services;

import java.util.UUID;

import java.util.List;

import vn.iuh.fit.document_service.dtos.folder.request.FolderCreateRequest;
import vn.iuh.fit.document_service.dtos.folder.response.FolderCreateResponse;
import vn.iuh.fit.document_service.dtos.folder.response.FolderGetByIdResponse;
import vn.iuh.fit.document_service.dtos.folder.response.FolderTreeNodeResponse;

public interface FolderService {
    FolderCreateResponse createFolder(FolderCreateRequest request);

    FolderGetByIdResponse getFolderById(UUID id, boolean includeDescendants);

    FolderCreateResponse renameFolder(UUID id, String newName);

    FolderCreateResponse moveFolder(UUID id, UUID targetParentId);

    void deleteFolder(UUID id, String actorId);

    FolderCreateResponse restoreFolder(UUID id);

    void purgeFolder(UUID id);

    List<FolderTreeNodeResponse> getFolderTree(UUID parentId);

    List<FolderGetByIdResponse> getFullTree(UUID rootFolderId);

    FolderGetByIdResponse getUserRoot(boolean includeDescendants);
}
