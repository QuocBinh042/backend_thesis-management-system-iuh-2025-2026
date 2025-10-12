package vn.iuh.fit.file.mappers;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import vn.iuh.fit.file.domain.FolderHierarchy;

import java.util.UUID;

@Mapper(componentModel = "spring")
public interface FolderHierarchyMapper {

    @Mapping(target = "ancestorId", source = "folderId")
    @Mapping(target = "descendantId", source = "folderId")
    @Mapping(target = "depth", constant = "0")
    FolderHierarchy toSelfRelation(UUID folderId);

    @Mapping(target = "ancestorId", source = "ancestorId")
    @Mapping(target = "descendantId", source = "descendantId")
    @Mapping(target = "depth", constant = "1")
    FolderHierarchy toDirectRelation(UUID ancestorId, UUID descendantId);

    @Mapping(target = "ancestorId", source = "ancestorId")
    @Mapping(target = "descendantId", source = "descendantId")
    @Mapping(target = "depth", source = "depth")
    FolderHierarchy toAncestorRelation(UUID ancestorId, UUID descendantId, Integer depth);
}
