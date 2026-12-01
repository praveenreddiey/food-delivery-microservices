package com.fooddelivery.restaurant.catalog;

import java.util.List;
import java.util.function.Function;
import org.springframework.data.domain.Page;

/** One page of a list. Our own shape, so Spring's internal page format never becomes part of the API. */
record PageResponse<T>(List<T> items, int page, int pageSize, long totalItems) {

    static <E, T> PageResponse<T> from(Page<E> page, Function<E, T> toItem) {
        return new PageResponse<>(page.getContent().stream().map(toItem).toList(),
                page.getNumber(), page.getSize(), page.getTotalElements());
    }
}
