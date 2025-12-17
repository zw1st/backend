package ru.ulstu.is.server.api.cart;

import java.util.List;

import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import ru.ulstu.is.server.api.cartItem.CartItemRq;
import ru.ulstu.is.server.api.cartItem.CartItemRs;
import ru.ulstu.is.server.configuration.Constants;
import ru.ulstu.is.server.entities.UserEntity;
import ru.ulstu.is.server.service.CartService;

@RestController
@RequestMapping(Constants.API_URL + CartController.URL)
public class CartController {
    public static final String URL = "/carts";

    private final CartService cartService;

    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    @GetMapping()
    public List<CartRs> getAll() {
        return cartService.getAll();
    }

    @GetMapping("/{id}")
    public CartRs get(@PathVariable String id) {
        return cartService.get(id);
    }

    @PostMapping()
    public CartRs create(String userId) {
        return cartService.create(userId);
    }

    @PostMapping("/{cartId}/items")
    public CartItemRs addToCart(@PathVariable String cartId, @RequestBody @Valid CartItemRq request) {
        return cartService.addToCart(cartId, request);
    }

    @PutMapping("/items/{itemId}")
    public CartItemRs updateQuantity(@PathVariable String itemId, @RequestParam @Min(1) int quantity) {
        return cartService.updateQuantity(itemId, quantity);
    }

    @DeleteMapping("/items/{itemId}")
    public void removeFromCart(@PathVariable String itemId) {
        cartService.removeFromCart(itemId);
    }

    // Очистить корзину
    @DeleteMapping("/{cartId}")
    public void clearCart(@PathVariable String cartId) {
        cartService.clearCart(cartId);
    }
}
