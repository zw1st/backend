package ru.ulstu.is.server.service;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import ru.ulstu.is.server.api.cart.CartRs;
import ru.ulstu.is.server.api.cartItem.CartItemRq;
import ru.ulstu.is.server.api.cartItem.CartItemRs;
import ru.ulstu.is.server.entities.CartEntity;
import ru.ulstu.is.server.entities.CartItemEntity;
import ru.ulstu.is.server.entities.ProductEntity;
import ru.ulstu.is.server.entities.UserEntity;
import ru.ulstu.is.server.error.NotFoundException;
import ru.ulstu.is.server.repositories.CartItemRepository;
import ru.ulstu.is.server.repositories.CartRepository;

@Service
public class CartService {
    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final ProductService productService;

    public CartService(CartRepository cartRepository, ProductService productService,
            CartItemRepository cartItemRepository) {
        this.cartRepository = cartRepository;
        this.cartItemRepository = cartItemRepository;
        this.productService = productService;
    }

    @Transactional(propagation = Propagation.MANDATORY)
    public CartEntity getEntity(String id) {
        return cartRepository.findById(id)
                .orElseThrow(() -> new NotFoundException(CartEntity.class, id));
    }

    @Transactional(readOnly = true)
    public List<CartRs> getAll() {
        return CartRs.fromList(cartRepository.findAll());
    }

    @Transactional(readOnly = true)
    public CartRs get(String id) {
        final CartEntity entity = getEntity(id);
        return CartRs.fromCart(entity);
    }

    @Transactional
    public CartRs create(String userId) {
        CartEntity entity = new CartEntity();
        entity.setUserId(userId);
        entity = cartRepository.save(entity);
        return CartRs.fromCart(entity);
    }

    @Transactional
    public CartItemRs addToCart(String cartId, CartItemRq request) {
        CartEntity cart = getEntity(cartId);
        ProductEntity product = productService.getEntity(request.productId());

        if (!product.getInStock() || product.getQuantity() < request.quantity()) {
            throw new RuntimeException(
                    "Недостаточно товара '" + product.getName() + "' на складе. " +
                            "Доступно: " + product.getQuantity() + " шт.");
        }

        Optional<CartItemEntity> existingItem = cartItemRepository
                .findByCartAndProduct(cart, product);

        CartItemEntity cartItem;
        if (existingItem.isPresent()) {
            cartItem = existingItem.get();
            cartItem.setQuantity(cartItem.getQuantity() + request.quantity());
        } else {
            cartItem = new CartItemEntity(cart, product, request.quantity());
        }

        cartItem = cartItemRepository.save(cartItem);
        return CartItemRs.from(cartItem);
    }

    @Transactional
    public CartItemRs updateQuantity(String itemId, int quantity) {
        CartItemEntity cartItem = cartItemRepository.findById(itemId)
                .orElseThrow(() -> new NotFoundException(CartItemEntity.class, itemId));

        if (quantity <= 0) {
            throw new RuntimeException("Количество должно быть положительным числом");
        }

        ProductEntity product = cartItem.getProduct();
        if (!product.getInStock() || product.getQuantity() < quantity) {
            throw new RuntimeException(
                    "Недостаточно товара '" + product.getName() + "' на складе. " +
                            "Доступно: " + product.getQuantity() + " шт.");
        }

        cartItem.setQuantity(quantity);
        cartItem = cartItemRepository.save(cartItem);
        return CartItemRs.from(cartItem);
    }

    @Transactional
    public void removeFromCart(String itemId) {
        CartItemEntity cartItem = cartItemRepository.findById(itemId)
                .orElseThrow(() -> new NotFoundException(CartItemEntity.class, itemId));

        cartItemRepository.delete(cartItem);
    }

    @Transactional
    public void clearCart(String cartId) {
        CartEntity cart = getEntity(cartId);
        cartItemRepository.deleteAllByCart(cart);
    }

    @Transactional
    public CartRs safeDelete(String id) {// освобождение товраов перед удалением
        final CartEntity entity = getEntity(id);
        clearCart(id);
        cartRepository.delete(entity);
        return CartRs.fromCart(entity);
    }
}
