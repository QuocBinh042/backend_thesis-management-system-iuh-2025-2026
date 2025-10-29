package vn.iuh.fit.document_service.services.Impl;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.springframework.stereotype.Service;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import vn.iuh.fit.document_service.dtos.folder.request.FolderCreateRequest;
import vn.iuh.fit.document_service.dtos.folder.response.FolderCreateResponse;
import vn.iuh.fit.document_service.dtos.folder.response.FolderGetByIdResponse;
import vn.iuh.fit.document_service.entity.DocumentVersion;
import vn.iuh.fit.document_service.entity.Folder;
import vn.iuh.fit.document_service.entity.FolderHierarchy;
import vn.iuh.fit.document_service.mappers.FolderMapper;
import vn.iuh.fit.document_service.repository.DocumentRepository;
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
        private final DocumentRepository documentRepository;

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
        @org.springframework.transaction.annotation.Transactional(readOnly = true)
        public FolderGetByIdResponse getFolderById(UUID id, boolean includeDescendants) {
                Folder folder = folderRepository.findById(id)
                                .orElseThrow(() -> new IllegalArgumentException("Folder not found"));

                return mapFolderToDriveResponse(folder, includeDescendants);
        }

        private FolderGetByIdResponse mapFolderToBasicResponse(Folder folder) {
                return FolderGetByIdResponse.builder()
                                .id(folder.getId())
                                .name(folder.getName())
                                .parentId(folder.getParent() != null ? folder.getParent().getId() : null)
                                .ownerId(folder.getOwnerId())
                                .folderType(folder.getFolderType() != null ? folder.getFolderType().name() : null)
                                .docCount(folder.getDocCount())
                                .totalSizeBytes(folder.getSize())
                                .visibility(folder.getVisibility() != null ? folder.getVisibility().name() : null)
                                .inheritPermissions(folder.getInheritPermissions())
                                .type("FOLDER")
                                .children(List.of())
                                .ancestors(List.of())
                                .build();
        }

        private FolderGetByIdResponse mapFolderToDriveResponse(Folder folder, boolean includeDescendants) {

                List<FolderGetByIdResponse> documentResponses = documentRepository.findByFolderId(folder.getId())
                                .stream()
                                .map(doc -> {
                                        DocumentVersion version = doc.getCurrentVersion();
                                        return FolderGetByIdResponse.builder()
                                                        .id(doc.getId())
                                                        .name(doc.getTitle())
                                                        .parentId(folder.getId())
                                                        .ownerId(doc.getOwnerId())
                                                        .type("DOCUMENT")
                                                        .mimeType(version != null ? version.getMimeType() : null)
                                                        .sizeBytes(version != null ? version.getSizeBytes() : null)
                                                        .status(doc.getStatus() != null ? doc.getStatus().name() : null)
                                                        .reviewStatus(doc.getReviewStatus() != null
                                                                        ? doc.getReviewStatus().name()
                                                                        : null)
                                                        .visibility(doc.getVisibility() != null
                                                                        ? doc.getVisibility().name()
                                                                        : null)
                                                        .children(null)
                                                        .build();
                                })
                                .collect(Collectors.toList());

                List<FolderGetByIdResponse> childrenResponses;
                if (includeDescendants) {
                        childrenResponses = folder.getChildren() != null
                                        ? folder.getChildren().stream()
                                                        .map(child -> mapFolderToDriveResponse(child, true))
                                                        .toList()
                                        : List.of();
                } else {
                        childrenResponses = folder.getChildren() != null
                                        ? folder.getChildren().stream()
                                                        .map(this::mapFolderToBasicResponse)
                                                        .toList()
                                        : List.of();
                }

                List<FolderGetByIdResponse> combinedChildren = Stream
                                .concat(childrenResponses.stream(), documentResponses.stream())
                                .toList();

                List<FolderGetByIdResponse.AncestorDTO> ancestors = new ArrayList<>();
                Folder current = folder.getParent();
                while (current != null) {
                        ancestors.add(new FolderGetByIdResponse.AncestorDTO(current.getId(), current.getName()));

                        current = current.getParent();
                }
                Collections.reverse(ancestors);

                return FolderGetByIdResponse.builder()
                                .id(folder.getId())
                                .name(folder.getName())
                                .parentId(folder.getParent() != null ? folder.getParent().getId() : null)
                                .ownerId(folder.getOwnerId())
                                .folderType(folder.getFolderType() != null ? folder.getFolderType().name() : null)
                                .docCount(folder.getDocCount())
                                .totalSizeBytes(folder.getSize())
                                .visibility(folder.getVisibility() != null ? folder.getVisibility().name() : null)
                                .inheritPermissions(folder.getInheritPermissions())
                                .type("FOLDER")
                                .children(combinedChildren)
                                .ancestors(ancestors)
                                .build();
        }
}