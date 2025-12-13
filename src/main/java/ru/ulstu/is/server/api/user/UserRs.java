package ru.ulstu.is.server.api.user;

import java.util.List;
import java.util.stream.StreamSupport;

import ru.ulstu.is.server.api.cart.CartRs;
import ru.ulstu.is.server.entities.UserEntity;

public record UserRs(
        String id,
        String login,
        String role,
        String password,
        CartRs cart) {

    public static UserRs from(UserEntity entity) {
        return new UserRs(entity.getId(), entity.getLogin(), entity.getRole().name(), entity.getPassword(),
                CartRs.fromCart(entity.getCart()));
    }

    public static List<UserRs> fromList(Iterable<UserEntity> entities) {
        return StreamSupport.stream(entities.spliterator(), false)
                .map(UserRs::from)
                .toList();
    }
}
