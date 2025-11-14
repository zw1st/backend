package ru.ulstu.is.server.api.cart;

import java.util.List;
import java.util.stream.StreamSupport;

import ru.ulstu.is.server.api.cartItem.CartItemRs;
import ru.ulstu.is.server.entities.CartEntity;
import ru.ulstu.is.server.entities.CartItemEntity;

public record CartRs(
        String id,
        List<CartItemRs> items,
        int totalItems, // общее количество товаров в корзине (сумма quantity)
        int totalPrice // общая стоимость корзины
) {

    public static CartRs from(String id, List<CartItemEntity> entities) {
        List<CartItemRs> items = CartItemRs.fromList(entities);

        int totalItems = entities.stream()
                .mapToInt(CartItemEntity::getQuantity)
                .sum();

        int totalPrice = entities.stream()
                .mapToInt(item -> item.getProduct().getPrice() * item.getQuantity())
                .sum();

        return new CartRs(id, items, totalItems, totalPrice);
    }

    public static CartRs fromCart(CartEntity cart) {
        return from(cart.getId(), cart.getItems());
    }

    public static List<CartRs> fromList(Iterable<CartEntity> entities) {
        return StreamSupport.stream(entities.spliterator(), false)
                .map(CartRs::fromCart)
                .toList();
    }
}
