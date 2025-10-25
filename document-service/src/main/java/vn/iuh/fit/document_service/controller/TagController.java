package vn.iuh.fit.document_service.controller;

import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.turkraft.springfilter.boot.Filter;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import vn.iuh.fit.document_service.dtos.PaginationResponse;
import vn.iuh.fit.document_service.dtos.tag.request.TagCreateRequest;
import vn.iuh.fit.document_service.dtos.tag.request.TagUpdateRequest;
import vn.iuh.fit.document_service.dtos.tag.response.TagResponse;
import vn.iuh.fit.document_service.entity.Tag;
import vn.iuh.fit.document_service.services.TagService;

@RestController
@RequiredArgsConstructor
@Slf4j
@RequestMapping("/api/v1/tags")
public class TagController {
    private final TagService tagService;

    @PostMapping
    public ResponseEntity<TagResponse> create(@Valid @RequestBody TagCreateRequest request) {
        return ResponseEntity.ok(tagService.create(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<TagResponse> update(@PathVariable UUID id, @Valid @RequestBody TagUpdateRequest request) {
        return ResponseEntity.ok(tagService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        tagService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}")
    public ResponseEntity<TagResponse> getById(@PathVariable("id") UUID id) {
        return ResponseEntity.ok(tagService.getById(id));
    }

    @GetMapping("/search")
    public ResponseEntity<?> search(
            @Filter(entityClass = Tag.class) Specification<Tag> spec,
            @RequestParam(name = "paged", defaultValue = "true") boolean paged,
            Pageable pageable) {
        if (paged) {
            PaginationResponse<TagResponse> resp = tagService.searchPaged(spec, pageable);
            return ResponseEntity.ok(resp);
        } else {
            List<TagResponse> list = tagService.searchAll(spec);
            return ResponseEntity.ok(list);
        }
    }

    @GetMapping
    public ResponseEntity<?> listAll(
            @RequestParam(name = "paged", defaultValue = "true") boolean paged,
            Pageable pageable) {
        if (paged) {
            PaginationResponse<TagResponse> resp = tagService.searchPaged(null, pageable);
            return ResponseEntity.ok(resp);
        } else {
            List<TagResponse> list = tagService.getAll();
            return ResponseEntity.ok(list);
        }
    }
}
