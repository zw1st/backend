package ru.ulstu.is.server.api.cartItem;

import java.util.List;

import ru.ulstu.is.server.entities.CartItemEntity;
import ru.ulstu.is.server.entities.ProductEntity;

public record CartItemRs(
        String id,
        String productId,
        String name,
        int price,
        int quantity,
        int totalPrice) {

    public static CartItemRs from(CartItemEntity entity) {
        ProductEntity product = entity.getProduct();
        return new CartItemRs(
                entity.getId(),
                product.getId(),
                product.getName(),
                product.getPrice(),
                entity.getQuantity(), // количество в корзине
                product.getPrice() * entity.getQuantity() // общая цена

        );
    }

    public static List<CartItemRs> fromList(List<CartItemEntity> entities) {
        return entities.stream()
                .map(CartItemRs::from)
                .toList();
    }
}
