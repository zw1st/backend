package ru.ulstu.is.server.api.category;

import java.util.List;
import java.util.stream.StreamSupport;

import ru.ulstu.is.server.entities.CategoryEntity;

public record CategoryRs(String id, String name) {

    public static CategoryRs from(CategoryEntity entity) {
        return new CategoryRs(entity.getId(), entity.getName());
    }

    public static List<CategoryRs> fromList(Iterable<CategoryEntity> entities) {
        return StreamSupport.stream(entities.spliterator(), false)
                .map(CategoryRs::from)
                .toList();
    }
}
