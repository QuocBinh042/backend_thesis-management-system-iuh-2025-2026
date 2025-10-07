package vn.iuh.fit.file.services;

import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.Pageable;

import reactor.core.publisher.Mono;
import vn.iuh.fit.file.dtos.request.DocumentTypeCreateRequest;
import vn.iuh.fit.file.dtos.response.DocumentTypeCreateResponse;
import vn.iuh.fit.file.dtos.response.DocumentTypeDetailsResponse;
import vn.iuh.fit.file.dtos.response.DocumentTypeResponse;
import vn.iuh.fit.file.dtos.response.Filter;
import vn.iuh.fit.file.dtos.response.PaginationResponse;

public interface DocumentTypeService {
    Mono<DocumentTypeCreateResponse> createDocumentType(DocumentTypeCreateRequest request);

    Mono<DocumentTypeDetailsResponse> getDocumentTypeById(UUID id);

    Mono<PaginationResponse<DocumentTypeResponse>> getAllDocumentTypes(Pageable pageable, String globalFilter);
}
