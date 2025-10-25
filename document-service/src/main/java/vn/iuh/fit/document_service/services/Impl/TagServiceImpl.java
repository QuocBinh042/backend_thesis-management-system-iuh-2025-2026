package vn.iuh.fit.document_service.services.Impl;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import vn.iuh.fit.document_service.dtos.PaginationResponse;
import vn.iuh.fit.document_service.dtos.tag.request.TagCreateRequest;
import vn.iuh.fit.document_service.dtos.tag.request.TagUpdateRequest;
import vn.iuh.fit.document_service.dtos.tag.response.TagResponse;
import vn.iuh.fit.document_service.entity.Tag;
import vn.iuh.fit.document_service.mappers.TagMapper;
import vn.iuh.fit.document_service.repository.TagRepository;
import vn.iuh.fit.document_service.services.TagService;

@Service
@RequiredArgsConstructor
@Slf4j
public class TagServiceImpl implements TagService {
    private final TagRepository tagRepository;
    private final TagMapper tagMapper;

    @Override
    public TagResponse create(TagCreateRequest request) {
        log.info("Create Tag: {}", request.getName());
        if (tagRepository.existsByNameIgnoreCase(request.getName())) {
            throw new IllegalArgumentException("Tag name already exists: " + request.getName());
        }

        Tag t = tagMapper.toEntity(request);
        if (request.getParentId() != null) {
            Tag parent = tagRepository.findById(request.getParentId())
                    .orElseThrow(() -> new IllegalArgumentException("Parent tag not found"));
            t.setParent(parent);
        }
        Tag saved = tagRepository.save(t);
        return tagMapper.toResponse(saved);
    }

    @Override
    public TagResponse update(UUID id, TagUpdateRequest request) {
        log.info("Update Tag: {}", id);
        Tag tag = tagRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("Tag not found"));
        tagMapper.updateEntity(tag, request);
        if (request.getParentId() != null) {
            Tag parent = tagRepository.findById(request.getParentId())
                    .orElseThrow(() -> new IllegalArgumentException("Parent tag not found"));
            tag.setParent(parent);
        } else {
            tag.setParent(null);
        }
        Tag updated = tagRepository.save(tag);
        return tagMapper.toResponse(updated);
    }

    @Override
    public void delete(UUID id) {
        log.info("Delete Tag: {}", id);
        if (!tagRepository.existsById(id)) {
            throw new IllegalArgumentException("Tag not found");
        }
        tagRepository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public TagResponse getById(UUID id) {
        Tag tag = tagRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("Tag not found"));
        return tagMapper.toResponse(tag);
    }

    @Override
    @Transactional(readOnly = true)
    public List<TagResponse> getAll() {
        return tagRepository.findAll().stream().map(tagMapper::toResponse).collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public PaginationResponse<TagResponse> searchPaged(Specification<Tag> spec, Pageable pageable) {
        Page<Tag> page = tagRepository.findAll(spec, pageable);
        List<TagResponse> content = page.getContent().stream().map(tagMapper::toResponse).collect(Collectors.toList());
        return PaginationResponse.<TagResponse>builder()
                .total(page.getTotalElements())
                .page(page.getNumber())
                .size(page.getSize())
                .content(content)
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public List<TagResponse> searchAll(Specification<Tag> spec) {
        return tagRepository.findAll(spec).stream().map(tagMapper::toResponse).collect(Collectors.toList());
    }
}
