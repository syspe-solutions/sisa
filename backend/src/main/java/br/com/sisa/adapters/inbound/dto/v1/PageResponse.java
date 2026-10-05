package br.com.sisa.adapters.inbound.dto.v1;

import java.util.List;

import br.com.sisa.application.common.PageResult;

public record PageResponse<T>(List<T> items, int page, int size, long totalElements, int totalPages) {

    public static <T> PageResponse<T> of(PageResult<T> result) {
        return new PageResponse<>(
                result.items(), result.page(), result.size(), result.totalElements(), result.totalPages());
    }
}
