package vn.iuh.fit.identity.services;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import vn.iuh.fit.identity.domain.response.PaginationResponse;
import vn.iuh.fit.identity.domain.response.ResPagination;

import java.util.List;

public interface PaginationService {
    @Deprecated
    <T> ResPagination<T> paginate(List<T> items, int page, int pageSize);

    @Deprecated
    <T> ResPagination<T> paginate(Page<T> page);

    <T> PaginationResponse<T> paginateList(List<T> items, int page, int pageSize);

    <T> PaginationResponse<T> paginatePage(Page<T> page);

    <T> Mono<PaginationResponse<T>> paginateReactive(Flux<T> data, int page, int pageSize);

    <T> Mono<PaginationResponse<T>> paginateReactive(Flux<T> data, int page, int pageSize, String sortBy, org.springframework.data.domain.Sort.Direction direction);

    Pageable createPageable(int page, int pageSize);

    Pageable createPageable(int page, int pageSize, String sortBy, org.springframework.data.domain.Sort.Direction direction);
}
