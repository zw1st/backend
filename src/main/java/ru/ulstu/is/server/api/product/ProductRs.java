package ru.ulstu.is.server.api.product;

import java.util.List;
import java.util.stream.StreamSupport;

import com.fasterxml.jackson.annotation.JsonProperty;

import ru.ulstu.is.server.api.brand.BrandRs;
import ru.ulstu.is.server.api.category.CategoryRs;
import ru.ulstu.is.server.entities.ProductEntity;

public record ProductRs(
        String id,
        String name,
        int price,
        String description,
        @JsonProperty("image_url") String imageUrl,
        int quantity,
        CategoryRs category,
        BrandRs brand,
        boolean inStock) {

    public static ProductRs from(ProductEntity entity) {
        return new ProductRs(
                entity.getId(),
                entity.getName(),
                entity.getPrice(),
                entity.getDescription(),
                entity.getImageUrl(),
                entity.getQuantity(),
                CategoryRs.from(entity.getCategory()),
                BrandRs.from(entity.getBrand()),
                entity.getInStock());
    }

    public static List<ProductRs> fromList(Iterable<ProductEntity> entities) {
        return StreamSupport.stream(entities.spliterator(), false)
                .map(ProductRs::from)
                .toList();
    }
}
