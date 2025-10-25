package vn.iuh.fit.document_service.mappers;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

import vn.iuh.fit.document_service.dtos.tag.request.TagCreateRequest;
import vn.iuh.fit.document_service.dtos.tag.request.TagUpdateRequest;
import vn.iuh.fit.document_service.dtos.tag.response.TagResponse;
import vn.iuh.fit.document_service.entity.Tag;

@Mapper(componentModel = "spring")
public interface TagMapper {
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "parent", ignore = true)
    Tag toEntity(TagCreateRequest dto);

    @Mapping(target = "parent", ignore = true)
    void updateEntity(@MappingTarget Tag tag, TagUpdateRequest dto);

    @Mapping(target = "parentId", source = "parent.id")
    @Mapping(target = "parentName", source = "parent.name")
    TagResponse toResponse(Tag tag);
}
