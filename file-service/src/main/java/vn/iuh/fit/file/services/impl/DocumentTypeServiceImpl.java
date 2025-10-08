package vn.iuh.fit.file.services.impl;

import java.util.UUID;
import java.util.List;

import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.r2dbc.core.R2dbcEntityTemplate;
import org.springframework.data.relational.core.query.Criteria;
import org.springframework.data.relational.core.query.Query;
import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import vn.iuh.fit.file.domain.DocumentType;
import vn.iuh.fit.file.dtos.PaginationResponse;
import vn.iuh.fit.file.dtos.DocumentType.request.DocumentTypeCreateRequest;
import vn.iuh.fit.file.dtos.DocumentType.response.DocumentTypeCreateResponse;
import vn.iuh.fit.file.dtos.DocumentType.response.DocumentTypeDetailsResponse;
import vn.iuh.fit.file.dtos.DocumentType.response.DocumentTypeResponse;
import vn.iuh.fit.file.enums.EntityStatus;
import vn.iuh.fit.file.mappers.DocumentTypeMapper;
import vn.iuh.fit.file.repositories.DocumentTypeRepository;
import vn.iuh.fit.file.services.DocumentTypeService;
import vn.iuh.fit.file.services.grpc.client.ProgramGrpcClient;
import vn.iuh.grpc.ProgramByIdRequest;

@Service
@RequiredArgsConstructor
@Slf4j
public class DocumentTypeServiceImpl implements DocumentTypeService {
        private final DocumentTypeRepository documentTypeRepository;
        private final DocumentTypeMapper documentTypeMapper;
        private final ProgramGrpcClient programGrpcClient;
        private final R2dbcEntityTemplate r2dbcEntityTemplate;
        private final DocumentTypeMapper mapper;

        @Override
        public Mono<DocumentTypeCreateResponse> createDocumentType(DocumentTypeCreateRequest request) {
                return programGrpcClient.getProgramById(
                                ProgramByIdRequest.newBuilder()
                                                .setId(request.getProgramId())
                                                .build())
                                .doOnNext(program -> log.info("Program found for DocumentType: {}", program.getName()))
                                .flatMap(program -> documentTypeRepository.existsByCode(request.getCode())
                                                .flatMap(exists -> {
                                                        if (Boolean.TRUE.equals(exists)) {
                                                                return Mono.error(new IllegalArgumentException(
                                                                                "DocumentType with code "
                                                                                                + request.getCode()
                                                                                                + " already exists."));
                                                        }

                                                        DocumentType entity = documentTypeMapper.toEntity(request);

                                                        return documentTypeRepository.save(entity);
                                                }))
                                .map(documentTypeMapper::toResponse)
                                .doOnError(error -> log.error(
                                                "Failed to create DocumentType for program {}: {}",
                                                request.getProgramId(),
                                                error.getMessage()));
        }

        @Override
        public Mono<DocumentTypeDetailsResponse> getDocumentTypeById(UUID id) {
                return documentTypeRepository.findByIdAndStatus(id, EntityStatus.ACTIVE)
                                .switchIfEmpty(Mono.error(new IllegalArgumentException(
                                                "DocumentType with id " + id + " not found.")))
                                .map(documentTypeMapper::toDetailsResponse)
                                .doOnError(error -> log.error("Failed to get DocumentType by id {}: {}",
                                                id,
                                                error.getMessage()));
        }

        @Override
        public Mono<PaginationResponse<DocumentTypeResponse>> getAllDocumentTypes(Pageable pageable,
                        String globalFilter) {
                Criteria criteria = Criteria.empty();
                if (globalFilter != null && !globalFilter.isEmpty()) {
                        criteria = Criteria.where("code").like("%" + globalFilter + "%")
                                        .or("name").like("%" + globalFilter + "%");
                }

                // if (filter != null && !filter.isEmpty()) {
                // for (Filter f : filter) {
                // criteria = criteria.and(Criteria.where(f.getField()).like("%" + f.getValue()
                // + "%"));
                // }
                // }

                Mono<Long> totalCountMono = r2dbcEntityTemplate.select(Query.query(criteria), DocumentType.class)
                                .count();

                Flux<DocumentTypeResponse> itemsFlux = r2dbcEntityTemplate.select(Query.query(criteria)
                                .sort(Sort.by(Sort.Order.desc("createdAt")))
                                .offset(pageable.getOffset())
                                .limit(pageable.getPageSize()), DocumentType.class)
                                .map(documentTypeMapper::toDocumentTypeResponse);

                return itemsFlux.collectList()
                                .zipWith(totalCountMono)
                                .map((tuple) -> {
                                        List<DocumentTypeResponse> items = tuple.getT1();
                                        long totalCount = tuple.getT2();

                                        return PaginationResponse.<DocumentTypeResponse>builder()
                                                        .items(items)
                                                        .page(pageable.getPageNumber() + 1)
                                                        .size(pageable.getPageSize())
                                                        .totalItems(items.size())
                                                        .totalElements(totalCount)
                                                        .build();
                                })
                                .doOnError(error -> log.error("Failed to get all DocumentTypes: {}",
                                                error.getMessage()));
        }

}
