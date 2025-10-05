package vn.iuh.fit.file.controllers;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import vn.iuh.fit.file.dtos.request.DocumentTypeCreateRequest;
import vn.iuh.fit.file.dtos.response.DocumentTypeCreateResponse;
import vn.iuh.fit.file.dtos.response.DocumentTypeDetailsResponse;
import vn.iuh.fit.file.dtos.response.DocumentTypeResponse;
import vn.iuh.fit.file.dtos.response.Filter;
import vn.iuh.fit.file.dtos.response.PaginationResponse;
import vn.iuh.fit.file.services.DocumentTypeService;

import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/document-types")
public class DocumentTypeController {
    private final DocumentTypeService documentTypeService;

    @GetMapping("/{id}")
    public Mono<DocumentTypeDetailsResponse> getDocumentType(@PathVariable("id") UUID id) {
        return documentTypeService.getDocumentTypeById(id);
    }

    @PostMapping()
    public Mono<DocumentTypeCreateResponse> createDocumentType(@RequestBody DocumentTypeCreateRequest request) {
        return documentTypeService.createDocumentType(request);
    }

    @GetMapping()
    public Mono<PaginationResponse<DocumentTypeResponse>> getAllDocumentTypes(
            Pageable pageable,
            @RequestParam(value = "global_filter", required = false) String globalFilter) {
        return documentTypeService.getAllDocumentTypes(pageable, globalFilter);
    }

}
