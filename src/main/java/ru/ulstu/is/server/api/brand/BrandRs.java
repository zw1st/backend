package ru.ulstu.is.server.api.brand;

import java.util.List;
import java.util.stream.StreamSupport;

import ru.ulstu.is.server.entities.BrandEntity;

public record BrandRs(String id, String name) {

    public static BrandRs from(BrandEntity entity) {
        return new BrandRs(entity.getId(), entity.getName());
    }

    public static List<BrandRs> fromList(Iterable<BrandEntity> entities) {
        return StreamSupport.stream(entities.spliterator(), false)
                .map(BrandRs::from)
                .toList();
    }
}