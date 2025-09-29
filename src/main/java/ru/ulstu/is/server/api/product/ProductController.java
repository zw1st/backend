package ru.ulstu.is.server.api.product;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.ConcurrentLinkedQueue;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.*;

import ru.ulstu.is.server.api.ExampleEntities.NotFoundException;
import ru.ulstu.is.server.api.brand.BrandController;
import ru.ulstu.is.server.api.category.CategoryController;
import ru.ulstu.is.server.configuration.Constants;
import ru.ulstu.is.server.dtos.ProductDto;

@RestController
@RequestMapping(Constants.API_URL + "/products")
public class ProductController {
    public static final String URL = "/product";
    private final String imageUrl = "https://prorisuem.ru/foto/7996/estetichnye_risunki_tsvetov_10.webp";
    private final Logger log = LoggerFactory.getLogger(ProductController.class);
    private final ConcurrentLinkedQueue<ProductDto> products;
    private final BrandController brandController;
    private final CategoryController categoryController;

    public ProductController(BrandController brandController, CategoryController categoryController) {
        this.brandController = brandController;
        this.categoryController = categoryController;
        products = new ConcurrentLinkedQueue<>(List.of(
                new ProductDto(generateId(), "зимняя куртка зеленая", 6500, "просто крутка",
                        "https://outmaxshop.ru/components/com_jshopping/files/img_products/40688/carhartt-40688-1.jpg",
                        5, categoryController.getByName("одежда и обувь").getId(),
                        // categoryController.getByName("одежда и обувь").getId(),
                        brandController.getByName("nike").getId(),
                        true),
                new ProductDto(generateId(), "телефон", 13860, "description", imageUrl, 10,
                        categoryController.getByName("одежда и обувь")
                                .getId(),
                        // categoryController.getByName("бытовая техника").getId(),
                        brandController.getByName("samsung").getId(),
                        true)));

    }

    @GetMapping
    public List<ProductDto> getAll() {
        log.debug("Get all products");
        return products.stream().toList();
    }

    @GetMapping("/{id}")
    public ProductDto get(@PathVariable String id) {
        log.debug("Get products wtih id {}", id);
        return products.stream()
                .filter(student -> student.getId().equals(id))
                .findAny()
                .orElseThrow(() -> new NotFoundException(ProductDto.class, id));
    }

    @PostMapping
    public ProductDto create(@RequestBody ProductDto newProduct) {
        log.debug("Create student wtih data {}", newProduct);
        newProduct.setId(generateId());
        newProduct.setBrand(brandController.get(newProduct.getBrandId()));
        newProduct.setCategory(categoryController.get(newProduct.getCategoryId()));
        products.add(newProduct);
        return newProduct;
    }

    @PutMapping("/{id}")
    public ProductDto edit(@PathVariable String id, @RequestBody ProductDto newProduct) {
        log.debug("Edit product wtih id {} and data {}", id, newProduct);
        final ProductDto existsProduct = get(id);
        existsProduct.setName(newProduct.getName());
        existsProduct.setPrice(newProduct.getPrice());
        existsProduct.setDescription(newProduct.getDescription());
        existsProduct.setImageUrl(newProduct.getImageUrl());
        existsProduct.setQuantity(newProduct.getQuantity());
        existsProduct.setCategoryId(newProduct.getCategoryId());
        existsProduct.setBrandId(newProduct.getBrandId());
        existsProduct.setInStock(newProduct.getInStock());
        return existsProduct;
    }

    @DeleteMapping("/{id}")
    public ProductDto delete(@PathVariable String id) {
        log.debug("Delete product wtih id {}", id);
        final ProductDto product = get(id);
        products.remove(product);
        return product;
    }

    private String generateId() {
        return UUID.randomUUID().toString().substring(0, 4); // например
    }
}
