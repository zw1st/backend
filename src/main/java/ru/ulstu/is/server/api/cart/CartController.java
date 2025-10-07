package ru.ulstu.is.server.api.cart;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.ConcurrentLinkedQueue;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.*;

import ru.ulstu.is.server.api.product.ProductController;
import ru.ulstu.is.server.configuration.Constants;
import ru.ulstu.is.server.dtos.CartItemDto;
import ru.ulstu.is.server.dtos.ProductDto;
import ru.ulstu.is.server.error.NotFoundException;

@RestController
@RequestMapping(Constants.API_URL + "/cart")
public class CartController {
    private final Logger log = LoggerFactory.getLogger(ProductController.class);
    private ConcurrentLinkedQueue<CartItemDto> items;
    private double totalPrice;
    private int totalItems;

    public CartController() {
        items = new ConcurrentLinkedQueue<>();
        totalPrice = 0;
        totalItems = 0;
    }

    @GetMapping
    public List<CartItemDto> getCart() {
        log.debug("Get all products from cart");
        return items.stream().toList();

    }

    @GetMapping("/{id}")
    public CartItemDto get(@PathVariable String id) {
        log.debug("Get products from cart wtih id {}", id);
        return items.stream()
                .filter(cartItem -> cartItem.getId().equals(id))
                .findAny()
                .orElseThrow(() -> new NotFoundException(ProductDto.class, id));
    }

    @PostMapping
    public CartItemDto create(@RequestBody CartItemDto newProduct) {
        log.debug("Create product wtih data {}", newProduct);
        newProduct.setId(generateId());
        items.add(newProduct);
        totalPrice += newProduct.getPrice() * newProduct.getCount();
        totalItems += newProduct.getCount();
        return newProduct;
    }

    @PutMapping("/{id}")
    public void edit(@PathVariable String id, @RequestBody CartItemDto newProduct) {
        log.debug("Edit product wtih id {} and data {}", id, newProduct);
        if (newProduct.getCount() <= 0) {
            delete(id);
            return;
        }
        final CartItemDto existsProduct = get(id);
        existsProduct.setCount(newProduct.getCount());
        totalPrice += (existsProduct.getCount() - newProduct.getCount()) * newProduct.getPrice();
        totalItems += existsProduct.getCount() - newProduct.getCount();
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable String id) {
        log.debug("Delete product wtih id {}", id);
        final CartItemDto product = get(id);
        items.remove(product);
        totalItems -= product.getCount();
        totalPrice -= product.getCount() * product.getPrice();
    }

    private String generateId() {
        return UUID.randomUUID().toString().substring(0, 4); // например
    }
}
