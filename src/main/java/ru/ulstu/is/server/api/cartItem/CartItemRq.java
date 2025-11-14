package ru.ulstu.is.server.api.cartItem;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

public record CartItemRq(
        @NotBlank() String productId,

        @Min(1) int quantity) {
}
