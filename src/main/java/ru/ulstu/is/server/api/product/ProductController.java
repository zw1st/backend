package ru.ulstu.is.server.api.product;

import java.util.List;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import ru.ulstu.is.server.configuration.Constants;
import ru.ulstu.is.server.pagable.PageHelper;
import ru.ulstu.is.server.pagable.PageRs;
import ru.ulstu.is.server.service.ProductService;

@RestController
@RequestMapping(Constants.API_URL + ProductController.URL)
public class ProductController {
    public static final String URL = "/products";
    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @GetMapping()
    public PageRs<ProductRs> getAll(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) Boolean inStock,
            @RequestParam(required = false) Integer minPrice,
            @RequestParam(required = false) Integer maxPrice,
            @RequestParam(required = false) List<String> brands,
            @RequestParam(required = false) List<String> categories,
            @RequestParam(defaultValue = "1") @Min(1) int page,
            @RequestParam(defaultValue = "6") @Min(1) int size) {
        if (search == null && inStock == null && minPrice == null &&
                maxPrice == null && brands == null && categories == null) {
            return productService.getAll(PageHelper.toPageable(page, size));
        }

        return productService.searchWithFilters(
                search, inStock, minPrice, maxPrice, brands, categories,
                PageHelper.toPageable(page, size));
    }

    @GetMapping("/{id}")
    public ProductRs get(@PathVariable String id) {
        return productService.get(id);
    }

    @PostMapping()
    public ProductRs create(@RequestBody @Valid ProductRq entity) {
        return productService.create(entity);
    }

    @PutMapping("/{id}")
    public ProductRs update(@PathVariable String id, @RequestBody @Valid ProductRq entity) {
        return productService.update(id, entity);
    }

    @DeleteMapping("/{id}")
    public ProductRs delete(@PathVariable String id) {
        return productService.delete(id);
    }
}