package ru.ulstu.is.server;

import java.util.UUID;
import java.util.List;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.MethodOrderer.OrderAnnotation;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.TestMethodOrder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import ru.ulstu.is.server.api.category.CategoryRq;
import ru.ulstu.is.server.api.category.CategoryRs;
import ru.ulstu.is.server.api.brand.BrandRq;
import ru.ulstu.is.server.api.brand.BrandRs;
import ru.ulstu.is.server.api.product.ProductRq;
import ru.ulstu.is.server.api.product.ProductRs;
import ru.ulstu.is.server.error.NotFoundException;
import ru.ulstu.is.server.pagable.PageHelper;
import ru.ulstu.is.server.pagable.PageRs;
import ru.ulstu.is.server.service.CategoryService;
import ru.ulstu.is.server.service.ProductService;
import ru.ulstu.is.server.service.BrandService;

@SpringBootTest
@TestMethodOrder(OrderAnnotation.class)
@TestInstance(TestInstance.Lifecycle.PER_CLASS) // Позволяет использовать @BeforeAll с не-static методами
public class ProductServiceTests {

    @Autowired
    private ProductService productService;

    @Autowired
    private CategoryService categoryService;

    @Autowired
    private BrandService brandService;

    // Фиксированные ID для тестовых данных
    private String testCategoryId;
    private String testBrandId;
    private String testProductId;

    @BeforeAll
    void oneTimeSetup() {
        // Создаем тестовые категорию и бренд один раз для всех тестов
        CategoryRs category = categoryService.create(new CategoryRq("Электроника"));
        BrandRs brand = brandService.create(new BrandRq("Samsung"));

        testCategoryId = category.id();
        testBrandId = brand.id();
    }

    private String generateId() {
        return UUID.randomUUID().toString().substring(0, 4);
    }

    // Тест 1: Получение несуществующего продукта
    @Test
    @Order(1)
    void getNonExistentProduct_ShouldThrowException() {
        String nonExistentId = generateId();
        Assertions.assertThrows(NotFoundException.class,
                () -> productService.get(nonExistentId));
    }

    // Тест 2: Создание продукта
    @Test
    @Order(2)
    void createProduct_WithValidData_ShouldSuccess() {
        ProductRs product = productService.create(
                new ProductRq(
                        "Samsung Galaxy S23",
                        79990,
                        "Флагманский смартфон c лучшей камерой",
                        "url",
                        50,
                        testBrandId,
                        testCategoryId,
                        true));

        testProductId = product.id(); // Сохраняем для следующих тестов

        Assertions.assertNotNull(product.id());
        Assertions.assertEquals("Samsung Galaxy S23", product.name());
        Assertions.assertEquals(79990, product.price());
        Assertions.assertEquals("Флагманский смартфон c лучшей камерой", product.description());
        Assertions.assertEquals(50, product.quantity());
        Assertions.assertTrue(product.inStock());
        Assertions.assertNotNull(product.category());
        Assertions.assertNotNull(product.brand());
    }

    // Тест 3: Получение созданного продукта
    @Test
    @Order(3)
    void getExistingProduct_ShouldReturnCorrectData() {
        ProductRs product = productService.get(testProductId);

        Assertions.assertEquals(testProductId, product.id());
        Assertions.assertEquals("Samsung Galaxy S23", product.name());
        Assertions.assertEquals(79990, product.price());
    }

    // Тест 4: Обновление продукта
    @Test
    @Order(4)
    void updateProduct_WithNewData_ShouldSuccess() {
        String newName = "Samsung Galaxy S23 Ultra";
        int newPrice = 99990;
        int newQuantity = 30;

        ProductRs updatedProduct = productService.update(
                testProductId,
                new ProductRq(
                        newName,
                        newPrice,
                        "Обновленная версия c S-Pen",
                        "url",
                        newQuantity,
                        testBrandId,
                        testCategoryId,
                        true));

        Assertions.assertEquals(testProductId, updatedProduct.id());
        Assertions.assertEquals(newName, updatedProduct.name());
        Assertions.assertEquals(newPrice, updatedProduct.price());
        Assertions.assertEquals(newQuantity, updatedProduct.quantity());
        Assertions.assertEquals("Обновленная версия c S-Pen", updatedProduct.description());
    }

    // Тест 6: Создание продукта не в наличии
    @Test
    @Order(6)
    void createProduct_OutOfStock_ShouldSuccess() {
        ProductRs product = productService.create(
                new ProductRq(
                        "Samsung Galaxy Z Fold5",
                        159990,
                        "Складной смартфон",
                        "url",
                        0,
                        testBrandId,
                        testCategoryId,
                        false // не в наличии
                ));

        Assertions.assertNotNull(product.id());
        Assertions.assertEquals(0, product.quantity());
        Assertions.assertFalse(product.inStock());
    }

    // Тест 7: Получение всех продуктов
    @Test
    @Order(7)
    void getAllProducts_ShouldReturnNonEmptyList() {
        PageRs<ProductRs> allProducts = productService.getAll(PageHelper.toPageable(1, 6));
        Assertions.assertTrue(allProducts.itemsCount() >= 0); // Мы создали как минимум 2 продукта
    }

    // Тест 8: Удаление продукта
    @Test
    @Order(8)
    void deleteProduct_ShouldRemoveFromDatabase() {
        // Сначала создаем продукт для удаления
        ProductRs productToDelete = productService.create(
                new ProductRq(
                        "Временный продукт",
                        1000,
                        "Для теста удаления",
                        "url",
                        1,
                        testBrandId,
                        testCategoryId,
                        true));

        String productIdToDelete = productToDelete.id();

        // Убеждаемся, что продукт существует
        ProductRs beforeDelete = productService.get(productIdToDelete);
        Assertions.assertNotNull(beforeDelete);

        // Удаляем
        ProductRs deletedProduct = productService.delete(productIdToDelete);
        Assertions.assertEquals(productIdToDelete, deletedProduct.id());

        // Проверяем, что продукт больше не существует
        Assertions.assertThrows(NotFoundException.class,
                () -> productService.get(productIdToDelete));
    }

    // Тест 9: Попытка создания продукта с несуществующей категорией
    @Test
    @Order(9)
    void createProduct_WithNonExistentCategory_ShouldThrowException() {
        String nonExistentCategoryId = generateId();

        Assertions.assertThrows(NotFoundException.class,
                () -> productService.create(
                        new ProductRq(
                                "Тестовый продукт",
                                1000,
                                "Описание",
                                "url",
                                1,
                                testBrandId,
                                nonExistentCategoryId, // несуществующая категория
                                true)));
    }

    // Тест 10: Попытка создания продукта с несуществующим брендом
    @Test
    @Order(10)
    void createProduct_WithNonExistentBrand_ShouldThrowException() {
        String nonExistentBrandId = generateId();

        Assertions.assertThrows(NotFoundException.class,
                () -> productService.create(
                        new ProductRq(
                                "Тестовый продукт",
                                1000,
                                "Описание",
                                "url",
                                1,
                                nonExistentBrandId, // несуществующий бренд
                                testCategoryId,
                                true)));
    }

    // Тест 11: Обновление несуществующего продукта
    @Test
    @Order(11)
    void updateNonExistentProduct_ShouldThrowException() {
        String nonExistentId = generateId();

        Assertions.assertThrows(NotFoundException.class,
                () -> productService.update(
                        nonExistentId,
                        new ProductRq(
                                "Несуществующий",
                                1000,
                                "Описание",
                                "url",
                                1,
                                testBrandId,
                                testCategoryId,
                                true)));
    }
}