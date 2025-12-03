package ru.ulstu.is.server;

import java.util.Objects;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import ru.ulstu.is.server.api.brand.BrandRq;
import ru.ulstu.is.server.api.cart.CartController;
import ru.ulstu.is.server.api.category.CategoryRq;
import ru.ulstu.is.server.api.product.ProductRq;
import ru.ulstu.is.server.api.user.UserController;
import ru.ulstu.is.server.api.user.UserRq;
import ru.ulstu.is.server.service.BrandService;
import ru.ulstu.is.server.service.CategoryService;
import ru.ulstu.is.server.service.ProductService;

@SpringBootApplication
public class ServerApplication implements CommandLineRunner {
    private final Logger log = LoggerFactory.getLogger(ServerApplication.class);

    private final BrandService brandService;
    private final CategoryService categoryService;
    private final ProductService productService;
    private final CartController cartController;
    private final UserController userController;

    public ServerApplication(BrandService brandService, CategoryService categoryService,
            ProductService productService, CartController cartController, UserController userController) {
        this.brandService = brandService;
        this.categoryService = categoryService;
        this.productService = productService;
        this.cartController = cartController;
        this.userController = userController;
    }

    private void populateData() {
        log.info("Create default brands");
        final var brand1 = brandService.create(new BrandRq("NIKE"));
        final var brand2 = brandService.create(new BrandRq("ABIBAS"));
        final var brand3 = brandService.create(new BrandRq("NEW BALANCE"));

        log.info("Create default categories");
        final var category1 = categoryService.create(new CategoryRq("категория 1"));
        final var category2 = categoryService.create(new CategoryRq("категория 2"));
        final var category3 = categoryService.create(new CategoryRq("категория 3"));

        log.info("Create default products");

        // Для Nike
        productService.create(new ProductRq("Nike Air Max", 12000, "Running shoes", "", 50,
                category1.id(), brand1.id()));
        productService.create(new ProductRq("Nike Dunk Low", 9000, "Casual sneakers", "", 30,
                category1.id(), brand1.id()));
        productService.create(new ProductRq("Nike Jordan 1", 15000, "Basketball shoes", "", 20,
                category1.id(), brand1.id()));
        productService.create(new ProductRq("Nike Metcon", 11000, "Training shoes", "/metcon.jpg", 15,
                category1.id(), brand1.id()));

        // Для Abibas
        productService.create(new ProductRq("Adidas Ultraboost", 13000, "Premium running", "/ultraboost.jpg", 40,
                category2.id(), brand2.id()));
        productService.create(new ProductRq("Adidas Stan Smith", 7000, "Classic white", "/stansmith.jpg", 25,
                category2.id(), brand2.id()));
        productService.create(new ProductRq("Adidas NMD", 10000, "Streetwear style", "", 10, category2.id(),
                brand2.id()));
        productService.create(new ProductRq("Adidas Predator", 16000, "Football boots", "", 5,
                category2.id(), brand2.id()));

        // Для New Balance
        productService.create(new ProductRq("New Balance 574", 8000, "Heritage sneaker", "", 4,
                category3.id(), brand3.id()));
        productService.create(new ProductRq("New Balance 990", 18000, "Made in USA", "", 12,
                category3.id(), brand3.id()));
        productService.create(new ProductRq("New Balance Fresh Foam", 11000, "Trail running", "/freshfoam.jpg", 8,
                category3.id(), brand3.id()));

        // cartController.create();
        // userController.create(new UserRq("abc", "qwertt"));
    }

    public static void main(String[] args) {
        SpringApplication.run(ServerApplication.class, args);
    }

    @Override
    public void run(String... args) throws Exception {
        if (args.length == 0) {
            return;
        }
        if (Objects.equals("--populate", args[0])) {
            populateData();
            return;
        }
    }
}
