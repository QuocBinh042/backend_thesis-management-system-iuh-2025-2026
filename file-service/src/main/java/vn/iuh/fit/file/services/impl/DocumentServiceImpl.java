package vn.iuh.fit.file.services.impl;

import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;
import vn.iuh.fit.file.domain.Document;
import vn.iuh.fit.file.dtos.Document.request.DocumentCreateRequest;
import vn.iuh.fit.file.dtos.Document.response.DocumentCreateResponse;
import vn.iuh.fit.file.mappers.DocumentMapper;
import vn.iuh.fit.file.repositories.DocumentRepository;
import vn.iuh.fit.file.services.DocumentService;

@Service
@RequiredArgsConstructor
public class DocumentServiceImpl implements DocumentService {
        private final DocumentRepository documentRepository;
        private final DocumentMapper documentMapper;

        @Override
        public Mono<DocumentCreateResponse> createDocument(DocumentCreateRequest request) {
                Document document = Document.builder()
                                .title(request.getTitle())
                                .build();
                return documentRepository.save(document)
                                .map(doc -> DocumentCreateResponse.builder()
                                                .id(doc.getId())
                                                .title(doc.getTitle())
                                                .build());
        }

}
