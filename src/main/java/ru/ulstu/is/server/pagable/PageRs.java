package ru.ulstu.is.server.pagable;

import java.util.List;
import java.util.function.Function;

import org.springframework.data.domain.Page;

public record PageRs<D>(
        List<D> items,
        int itemsCount,
        int currentPage,
        int currentSize,
        int totalPages,
        long totalItems,
        boolean isFirst,
        boolean isLast,
        boolean hasNext,
        boolean hasPrevious) {
    public static <D, E> PageRs<D> from(Page<E> page, Function<E, D> mapper) {
        List<D> items = page.getContent().stream()
                .map(mapper)
                .toList();

        return new PageRs<>(
                items,
                items.size(),
                page.getNumber() + 1, // Spring Data использует 0-based, мы делаем 1-based
                page.getSize(),
                page.getTotalPages(),
                page.getTotalElements(),
                page.isFirst(),
                page.isLast(),
                page.hasNext(),
                page.hasPrevious());
    }
}