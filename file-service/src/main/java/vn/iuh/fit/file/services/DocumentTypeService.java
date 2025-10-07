package vn.iuh.fit.file.services;

import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.Pageable;

import reactor.core.publisher.Mono;
import vn.iuh.fit.file.dtos.Filter;
import vn.iuh.fit.file.dtos.PaginationResponse;
import vn.iuh.fit.file.dtos.DocumentType.request.DocumentTypeCreateRequest;
import vn.iuh.fit.file.dtos.DocumentType.response.DocumentTypeCreateResponse;
import vn.iuh.fit.file.dtos.DocumentType.response.DocumentTypeDetailsResponse;
import vn.iuh.fit.file.dtos.DocumentType.response.DocumentTypeResponse;

public interface DocumentTypeService {
    Mono<DocumentTypeCreateResponse> createDocumentType(DocumentTypeCreateRequest request);

    Mono<DocumentTypeDetailsResponse> getDocumentTypeById(UUID id);

    Mono<PaginationResponse<DocumentTypeResponse>> getAllDocumentTypes(Pageable pageable, String globalFilter);
}
