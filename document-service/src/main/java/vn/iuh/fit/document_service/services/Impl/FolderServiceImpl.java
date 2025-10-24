package vn.iuh.fit.document_service.services.Impl;

import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import vn.iuh.fit.document_service.dtos.folder.request.FolderCreateRequest;
import vn.iuh.fit.document_service.dtos.folder.response.FolderCreateResponse;
import vn.iuh.fit.document_service.dtos.folder.response.FolderGetByIdResponse;
import vn.iuh.fit.document_service.entity.Folder;
import vn.iuh.fit.document_service.entity.FolderHierarchy;
import vn.iuh.fit.document_service.mappers.FolderMapper;
import vn.iuh.fit.document_service.repository.FolderHierarchyRepository;
import vn.iuh.fit.document_service.repository.FolderRepository;
import vn.iuh.fit.document_service.services.FolderService;
import vn.iuh.fit.document_service.services.grpc.client.UserServiceGrpcClient;
import vn.iuh.grpc.FetcherUserByIdRequest;

@Service
@RequiredArgsConstructor
@Slf4j
public class FolderServiceImpl implements FolderService {
    private final FolderRepository folderRepository;
    private final FolderMapper folderMapper;
    private final UserServiceGrpcClient userServiceGrpcClient;
    private final FolderHierarchyRepository folderHierarchyRepository;

    @Override
    @Transactional
    public FolderCreateResponse createFolder(FolderCreateRequest request) {
        UUID parentId = request.getParentId();

        folderRepository.findByNameAndParentId(request.getName(), parentId)
                .ifPresent(f -> {
                    throw new IllegalArgumentException(
                            "Folder with the same name already exists in this parent folder.");
                });

        Folder parent = null;
        if (parentId != null) {
            parent = folderRepository.findById(parentId)
                    .orElseThrow(() -> new IllegalArgumentException("Parent folder not found."));
        }

        var userResponse = userServiceGrpcClient.getUserById(
                FetcherUserByIdRequest.newBuilder()
                        .setId(request.getOwnerId())
                        .build());

        if (userResponse == null || userResponse.getId().isEmpty()) {
            throw new IllegalArgumentException("Owner user not found in Identity Service");
        }

        Folder folder = folderMapper.toEntity(request);
        folder.setParent(parent);

        Folder savedFolder = folderRepository.save(folder);
        log.info("Folder created successfully: {} (Parent: {})",
                savedFolder.getName(),
                parent != null ? parent.getId() : "root");

        folderHierarchyRepository.save(FolderHierarchy.builder()
                .ancestor(savedFolder)
                .descendant(savedFolder)
                .depth(0)
                .build());

        if (parent != null) {
            List<FolderHierarchy> parentAncestors = folderHierarchyRepository.findByDescendant_Id(parentId);
            for (FolderHierarchy ph : parentAncestors) {
                folderHierarchyRepository.save(FolderHierarchy.builder()
                        .ancestor(ph.getAncestor())
                        .descendant(savedFolder)
                        .depth(ph.getDepth() + 1)
                        .build());
            }
        }

        return folderMapper.toResponse(savedFolder);
    }

    @Override
    public FolderGetByIdResponse getFolderById(UUID id, boolean includeChildren, boolean includeAncestors) {
        Folder folder = folderRepository.findByIdWithAncestors(id)
                .orElseThrow(() -> new IllegalArgumentException("Folder not found."));

        return mapFolderToResponse(folder, includeChildren, includeAncestors);
    }

    private FolderGetByIdResponse mapFolderToResponse(Folder folder, boolean includeChildren,
            boolean includeAncestors) {
        FolderGetByIdResponse response = FolderGetByIdResponse.builder()
                .id(folder.getId())
                .name(folder.getName())
                .ownerId(folder.getOwnerId())
                .parentId(folder.getParent() != null ? folder.getParent().getId() : null)
                .docCount(folder.getDocCount())
                .folderType(folder.getFolderType().name())
                .visibility(folder.getVisibility().name())
                .inheritPermissions(folder.getInheritPermissions())
                .totalSizeBytes(folder.getSize())
                .build();

        if (includeChildren && folder.getChildren() != null) {
            response.setChildren(folder.getChildren().stream()
                    .map(child -> mapFolderToResponse(child, true, false))
                    .toList());
        }

        if (includeAncestors && folder.getAncestors() != null) {
            response.setAncestors(
                    folder.getAncestors() != null
                            ? folder.getAncestors().stream()
                                    .filter(fa -> !fa.getAncestor().getId().equals(folder.getId()))
                                    .map(fa -> new FolderGetByIdResponse.AncestorDTO(
                                            fa.getAncestor().getId(),
                                            fa.getAncestor().getName()))
                                    .toList()
                            : List.of());

        }

        return response;
    }

}