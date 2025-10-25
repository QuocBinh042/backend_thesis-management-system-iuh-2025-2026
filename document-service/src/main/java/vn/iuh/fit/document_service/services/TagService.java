package vn.iuh.fit.document_service.services;

import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;

import vn.iuh.fit.document_service.dtos.PaginationResponse;
import vn.iuh.fit.document_service.dtos.tag.request.TagCreateRequest;
import vn.iuh.fit.document_service.dtos.tag.request.TagUpdateRequest;
import vn.iuh.fit.document_service.dtos.tag.response.TagResponse;
import vn.iuh.fit.document_service.entity.Tag;

public interface TagService {
    TagResponse create(TagCreateRequest request);

    TagResponse update(UUID id, TagUpdateRequest request);

    void delete(UUID id);

    TagResponse getById(UUID id);

    List<TagResponse> getAll();

    PaginationResponse<TagResponse> searchPaged(Specification<Tag> spec, Pageable pageable);

    List<TagResponse> searchAll(Specification<Tag> spec);
}
