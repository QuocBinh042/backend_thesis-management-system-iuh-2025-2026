package vn.iuh.fit.file.mappers;

import org.mapstruct.Mapper;

import vn.iuh.fit.file.domain.Folder;
import vn.iuh.fit.file.dtos.Folder.request.FolderCreateRequest;
import vn.iuh.fit.file.dtos.Folder.response.FolderCreateResponse;
import vn.iuh.fit.file.dtos.Folder.response.FolderDetailsSubResponse;

@Mapper(componentModel = "spring")
public interface FolderMapper {
    Folder toEntity(FolderCreateRequest request);

    FolderCreateResponse toCreateResponse(Folder folder);

    FolderDetailsSubResponse toDetailsSubResponse(Folder folder);
}
