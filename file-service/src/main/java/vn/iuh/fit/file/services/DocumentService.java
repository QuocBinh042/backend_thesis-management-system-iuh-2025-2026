package vn.iuh.fit.file.services;

import reactor.core.publisher.Mono;
import vn.iuh.fit.file.dtos.request.DocumentCreateRequest;
import vn.iuh.fit.file.dtos.response.DocumentCreateResponse;

public interface DocumentService {
    Mono<DocumentCreateResponse> createDocument(DocumentCreateRequest request);
}
