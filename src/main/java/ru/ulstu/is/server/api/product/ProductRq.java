package ru.ulstu.is.server.api.product;

import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import ru.ulstu.is.server.validation.name.Name;

public record ProductRq(
        @Name @NotBlank String name,
        int price,
        String description,
        @JsonProperty("image_url") String imageUrl,
        int quantity,
        @NotNull String categoryId,
        @NotNull String brandId,
        boolean inStock) {

}
