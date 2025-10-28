package vn.iuh.fit.document_service.services.Impl;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import vn.iuh.fit.document_service.dtos.folder.request.FolderCreateRequest;
import vn.iuh.fit.document_service.dtos.folder.response.FolderCreateResponse;
import vn.iuh.fit.document_service.dtos.folder.response.FolderGetByIdResponse;
import vn.iuh.fit.document_service.entity.Document;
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
        public FolderGetByIdResponse getFolderById(UUID id, boolean includeChildren, boolean includeAncestors) {
                Folder folder;

                if (includeChildren) {
                        folder = folderRepository.findByIdWithChildren(id)
                                        .orElseThrow(() -> new IllegalArgumentException("Folder not found"));
                } else if (includeAncestors) {
                        folder = folderRepository.findByIdWithAncestors(id)
                                        .orElseThrow(() -> new IllegalArgumentException("Folder not found"));
                } else {
                        folder = folderRepository.findById(id)
                                        .orElseThrow(() -> new IllegalArgumentException("Folder not found"));
                }

                return mapFolderToResponse(folder, includeChildren, includeAncestors);
        }

        private FolderGetByIdResponse mapFolderToResponse(Folder folder, boolean includeChildren,
                        boolean includeAncestors) {
                // Load documents cho folder hiện tại
                List<Document> documents = documentRepository.findAllByFolderId(folder.getId());

                FolderGetByIdResponse response = FolderGetByIdResponse.builder()
                                .id(folder.getId())
                                .name(folder.getName())
                                .parentId(folder.getParent() != null ? folder.getParent().getId() : null)
                                .ownerId(folder.getOwnerId())
                                .inheritPermissions(folder.getInheritPermissions())
                                .folderType(folder.getFolderType() != null ? folder.getFolderType().name() : null)
                                .docCount(folder.getDocCount())
                                .totalSizeBytes(folder.getSize())
                                .visibility(folder.getVisibility() != null ? folder.getVisibility().name() : null)
                                .build();

                // Map documents
                if (documents != null && !documents.isEmpty()) {
                        List<FolderGetByIdResponse.DocumentItemResponse> docResponses = ((List<Document>) documents)
                                        .stream()
                                        .map(doc -> {
                                                DocumentVersion version = doc.getCurrentVersion();
                                                return FolderGetByIdResponse.DocumentItemResponse.builder()
                                                                .id(doc.getId())
                                                                .title(doc.getTitle())
                                                                .mimeType(version != null ? version.getMimeType()
                                                                                : null)
                                                                .status(doc.getStatus() != null ? doc.getStatus().name()
                                                                                : null)
                                                                .reviewStatus(doc.getReviewStatus() != null
                                                                                ? doc.getReviewStatus().name()
                                                                                : null)
                                                                .visibility(doc.getVisibility() != null
                                                                                ? doc.getVisibility().name()
                                                                                : null)
                                                                .build();
                                        }).collect(Collectors.toList());
                        response.setDocuments(docResponses);
                }

                // Map children
                if (includeChildren && folder.getChildren() != null && !folder.getChildren().isEmpty()) {
                        List<FolderGetByIdResponse> childrenResponses = folder.getChildren().stream()
                                        .map(child -> mapFolderToResponse(child, true, false)) // gọi lại
                                                                                               // mapFolderToResponse
                                                                                               // cho từng child
                                        .collect(Collectors.toList());
                        response.setChildren(childrenResponses);
                }

                // Map ancestors
                if (includeAncestors && folder.getAncestors() != null && !folder.getAncestors().isEmpty()) {
                        List<FolderGetByIdResponse.AncestorDTO> ancestorResponses = folder.getAncestors().stream()
                                        .filter(fa -> fa.getAncestor() != null
                                                        && !fa.getAncestor().getId().equals(folder.getId()))
                                        .map(fa -> new FolderGetByIdResponse.AncestorDTO(fa.getAncestor().getId(),
                                                        fa.getAncestor().getName()))
                                        .collect(Collectors.toList());
                        response.setAncestors(ancestorResponses);
                }

                return response;
        }

}