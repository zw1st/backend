package ru.ulstu.is.server.repositories;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import ru.ulstu.is.server.entities.CartEntity;
import ru.ulstu.is.server.entities.CartItemEntity;
import ru.ulstu.is.server.entities.ProductEntity;

@Repository
public interface CartItemRepository extends JpaRepository<CartItemEntity, String> {

    Optional<CartItemEntity> findByCartAndProduct(CartEntity cart, ProductEntity product);

    void deleteAllByCart(CartEntity cart);

    List<CartItemEntity> findAllByCart(CartEntity cart);
}
