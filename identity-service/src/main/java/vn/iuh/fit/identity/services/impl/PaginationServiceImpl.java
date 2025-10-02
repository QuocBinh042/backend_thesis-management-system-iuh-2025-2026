package vn.iuh.fit.identity.services.impl;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import vn.iuh.fit.identity.domain.response.PaginationResponse;
import vn.iuh.fit.identity.domain.response.ResPagination;
import vn.iuh.fit.identity.services.PaginationService;

import java.util.List;

@Service
public class PaginationServiceImpl implements PaginationService {

    @Override
    @Deprecated
    public <T> ResPagination<T> paginate(List<T> items, int page, int pageSize) {
        int totalItems = items.size();
        if (pageSize <= 0) {
            return new ResPagination<>(items, totalItems, 1, 1, totalItems);
        }

        int totalPages = (int) Math.ceil((double) totalItems / pageSize);
        int pageNumber = Math.max(1, Math.min(page, totalPages));
        int fromIndex = (pageNumber - 1) * pageSize;
        int toIndex = Math.min(fromIndex + pageSize, totalItems);
        List<T> slice = items.subList(fromIndex, toIndex);

        return new ResPagination<>(slice, totalItems, totalPages, pageNumber, pageSize);
    }

    @Override
    @Deprecated
    public <T> ResPagination<T> paginate(Page<T> page) {
        List<T> content = page.getContent();
        long totalItems = page.getTotalElements();
        int totalPages = page.getTotalPages();
        int pageNumber = page.getNumber() + 1;
        int effectiveSize = page.getSize();

        return new ResPagination<>(content, totalItems, totalPages, pageNumber, effectiveSize);
    }

    @Override
    public <T> PaginationResponse<T> paginateList(List<T> items, int page, int pageSize) {
        int totalItems = items.size();
        if (pageSize <= 0) {
            return PaginationResponse.<T>builder()
                    .total(totalItems)
                    .page(1)
                    .size(totalItems)
                    .content(items)
                    .build();
        }

        int totalPages = (int) Math.ceil((double) totalItems / pageSize);
        int pageNumber = Math.max(1, Math.min(page, totalPages));
        int fromIndex = (pageNumber - 1) * pageSize;
        int toIndex = Math.min(fromIndex + pageSize, totalItems);
        List<T> slice = items.subList(fromIndex, toIndex);

        return PaginationResponse.<T>builder()
                .total(totalItems)
                .page(pageNumber)
                .size(pageSize)
                .content(slice)
                .build();
    }

    @Override
    public <T> PaginationResponse<T> paginatePage(Page<T> page) {
        return PaginationResponse.<T>builder()
                .total(page.getTotalElements())
                .page(page.getNumber() + 1)
                .size(page.getSize())
                .content(page.getContent())
                .build();
    }

    @Override
    public <T> Mono<PaginationResponse<T>> paginateReactive(Flux<T> data, int page, int pageSize) {
        long skip = (long) (page - 1) * pageSize;
        
        return Mono.zip(
                data.count(),
                data.skip(skip).take(pageSize).collectList()
        ).map(tuple -> PaginationResponse.<T>builder()
                .total(tuple.getT1())
                .page(page)
                .size(pageSize)
                .content(tuple.getT2())
                .build());
    }

    @Override
    public <T> Mono<PaginationResponse<T>> paginateReactive(Flux<T> data, int page, int pageSize, String sortBy, Sort.Direction direction) {
        long skip = (long) (page - 1) * pageSize;
        
        return Mono.zip(
                data.count(),
                data.skip(skip).take(pageSize).collectList()
        ).map(tuple -> PaginationResponse.<T>builder()
                .total(tuple.getT1())
                .page(page)
                .size(pageSize)
                .content(tuple.getT2())
                .build());
    }

    @Override
    public Pageable createPageable(int page, int pageSize) {
        if (pageSize <= 0) {
            return Pageable.unpaged();
        }
        int pageIndex = Math.max(0, page - 1);
        return PageRequest.of(pageIndex, pageSize);
    }

    @Override
    public Pageable createPageable(int page, int pageSize, String sortBy, Sort.Direction direction) {
        if (pageSize <= 0) {
            return Pageable.unpaged();
        }
        int pageIndex = Math.max(0, page - 1);
        Sort sort = Sort.by(direction, sortBy);
        return PageRequest.of(pageIndex, pageSize, sort);
    }
}

