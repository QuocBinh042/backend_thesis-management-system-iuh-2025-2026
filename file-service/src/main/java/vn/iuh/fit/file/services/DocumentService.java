package vn.iuh.fit.file.services;

import reactor.core.publisher.Mono;
import vn.iuh.fit.file.dtos.Document.request.DocumentCreateRequest;
import vn.iuh.fit.file.dtos.Document.response.DocumentCreateResponse;

public interface DocumentService {
    Mono<DocumentCreateResponse> createDocument(DocumentCreateRequest request);
}
