package vn.iuh.fit.document_service.services.Impl;

import java.util.List;

import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;
import vn.iuh.fit.document_service.dtos.trash.TrashDocumentResponse;
import vn.iuh.fit.document_service.dtos.trash.TrashFolderResponse;
import vn.iuh.fit.document_service.dtos.trash.TrashResponse;
import vn.iuh.fit.document_service.entity.Document;
import vn.iuh.fit.document_service.entity.Folder;
import vn.iuh.fit.document_service.enums.EntityStatus;
import vn.iuh.fit.document_service.repository.DocumentRepository;
import vn.iuh.fit.document_service.repository.FolderRepository;
import vn.iuh.fit.document_service.services.TrashService;
import vn.iuh.fit.document_service.security.RequestUserContext;
import vn.iuh.fit.document_service.security.AccessControlService;

@Service
@RequiredArgsConstructor
public class TrashServiceImpl implements TrashService {

    private final FolderRepository folderRepository;
    private final DocumentRepository documentRepository;
    private final RequestUserContext userContext;
    private final AccessControlService accessControlService;

    @Override
    public TrashResponse getTrashContents() {
        String userId = userContext.requireUserId();

        List<TrashFolderResponse> folders = folderRepository.findAllByStatus(EntityStatus.DELETED).stream()
                .filter(folder -> accessControlService.canManageFolder(folder, userId))
                .map(this::mapFolderToResponse)
                .toList();

        List<TrashDocumentResponse> documents = documentRepository.findAllByStatus(EntityStatus.DELETED).stream()
                .filter(document -> accessControlService.canManageDocument(document, userId))
                .map(this::mapDocumentToResponse)
                .toList();

        return TrashResponse.builder()
                .folders(folders)
                .documents(documents)
                .build();
    }

    private TrashFolderResponse mapFolderToResponse(Folder folder) {
        return TrashFolderResponse.builder()
                .id(folder.getId())
                .name(folder.getName())
                .ownerId(folder.getOwnerId())
                .parentId(folder.getParent() != null ? folder.getParent().getId() : null)
                .updatedAt(folder.getUpdatedAt())
                .deletedAt(folder.getDeletedAt())
                .deletedBy(folder.getDeletedBy())
                .build();
    }

    private TrashDocumentResponse mapDocumentToResponse(Document document) {
        return TrashDocumentResponse.builder()
                .id(document.getId())
                .title(document.getTitle())
                .ownerId(document.getOwnerId())
                .folderId(document.getFolder() != null ? document.getFolder().getId() : null)
                .updatedAt(document.getUpdatedAt())
                .deletedAt(document.getDeletedAt())
                .deletedBy(document.getDeletedBy())
                .build();
    }
}
