package vn.iuh.fit.document_service.mappers;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import org.mapstruct.Mapper;
import org.mapstruct.Named;

import vn.iuh.fit.document_service.dtos.folder.request.FolderCreateRequest;
import vn.iuh.fit.document_service.dtos.folder.response.FolderCreateResponse;
import vn.iuh.fit.document_service.dtos.folder.response.FolderCreateResponse.FolderChildResponse;
import vn.iuh.fit.document_service.entity.Folder;

@Mapper(componentModel = "spring")
public interface FolderMapper {
    Folder toEntity(FolderCreateRequest request);

    FolderCreateResponse toResponse(Folder folder);

    @Named("mapParentId")
    default UUID mapParentId(Folder parent) {
        return parent != null ? parent.getId() : null;
    }

    @Named("mapChildren")
    default List<FolderChildResponse> mapChildren(List<Folder> children) {
        if (children == null)
            return null;
        return children.stream()
                .map(child -> new FolderChildResponse(child.getId(), child.getName()))
                .collect(Collectors.toList());
    }
}
