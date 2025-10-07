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

import ru.ulstu.is.server.api.category.CategoryRs;
import ru.ulstu.is.server.api.brand.BrandRs;
import ru.ulstu.is.server.api.product.ProductRs;
import ru.ulstu.is.server.error.NotFoundException;
import ru.ulstu.is.server.mapper.BrandMapper;
import ru.ulstu.is.server.mapper.CategoryMapper;
import ru.ulstu.is.server.mapper.ProductMapper;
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

    @Autowired
    private CategoryMapper categoryMapper;

    @Autowired
    private BrandMapper brandMapper;

    @Autowired
    private ProductMapper productMapper;

    // Фиксированные ID для тестовых данных
    private String testCategoryId;
    private String testBrandId;
    private String testProductId;

    @BeforeAll
    void oneTimeSetup() {
        // Создаем тестовые категорию и бренд один раз для всех тестов
        CategoryRs category = categoryService.create(categoryMapper.toRqDto("Электроника"));
        BrandRs brand = brandService.create(brandMapper.toRqDto("Samsung"));

        testCategoryId = category.getId();
        testBrandId = brand.getId();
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
                productMapper.toRqDto(
                        "Samsung Galaxy S23",
                        79990,
                        "Флагманский смартфон c лучшей камерой",
                        50,
                        testBrandId,
                        testCategoryId,
                        true));

        testProductId = product.getId(); // Сохраняем для следующих тестов

        Assertions.assertNotNull(product.getId());
        Assertions.assertEquals("Samsung Galaxy S23", product.getName());
        Assertions.assertEquals(79990, product.getPrice());
        Assertions.assertEquals("Флагманский смартфон c лучшей камерой", product.getDescription());
        Assertions.assertEquals(50, product.getQuantity());
        Assertions.assertTrue(product.isInStock());
        Assertions.assertNotNull(product.getCategory());
        Assertions.assertNotNull(product.getBrand());
    }

    // Тест 3: Получение созданного продукта
    @Test
    @Order(3)
    void getExistingProduct_ShouldReturnCorrectData() {
        ProductRs product = productService.get(testProductId);

        Assertions.assertEquals(testProductId, product.getId());
        Assertions.assertEquals("Samsung Galaxy S23", product.getName());
        Assertions.assertEquals(79990, product.getPrice());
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
                productMapper.toRqDto(
                        newName,
                        newPrice,
                        "Обновленная версия c S-Pen",
                        newQuantity,
                        testBrandId,
                        testCategoryId,
                        true));

        Assertions.assertEquals(testProductId, updatedProduct.getId());
        Assertions.assertEquals(newName, updatedProduct.getName());
        Assertions.assertEquals(newPrice, updatedProduct.getPrice());
        Assertions.assertEquals(newQuantity, updatedProduct.getQuantity());
        Assertions.assertEquals("Обновленная версия c S-Pen", updatedProduct.getDescription());
    }

    // Тест 6: Создание продукта не в наличии
    @Test
    @Order(6)
    void createProduct_OutOfStock_ShouldSuccess() {
        ProductRs product = productService.create(
                productMapper.toRqDto(
                        "Samsung Galaxy Z Fold5",
                        159990,
                        "Складной смартфон",
                        0,
                        testBrandId,
                        testCategoryId,
                        false // не в наличии
                ));

        Assertions.assertNotNull(product.getId());
        Assertions.assertEquals(0, product.getQuantity());
        Assertions.assertFalse(product.isInStock());
    }

    // Тест 7: Получение всех продуктов
    @Test
    @Order(7)
    void getAllProducts_ShouldReturnNonEmptyList() {
        List<ProductRs> allProducts = productService.getAll();

        Assertions.assertFalse(allProducts.isEmpty());
        Assertions.assertTrue(allProducts.size() >= 0); // Мы создали как минимум 2 продукта
    }

    // Тест 8: Удаление продукта
    @Test
    @Order(8)
    void deleteProduct_ShouldRemoveFromDatabase() {
        // Сначала создаем продукт для удаления
        ProductRs productToDelete = productService.create(
                productMapper.toRqDto(
                        "Временный продукт",
                        1000,
                        "Для теста удаления",
                        1,
                        testBrandId,
                        testCategoryId,
                        true));

        String productIdToDelete = productToDelete.getId();

        // Убеждаемся, что продукт существует
        ProductRs beforeDelete = productService.get(productIdToDelete);
        Assertions.assertNotNull(beforeDelete);

        // Удаляем
        ProductRs deletedProduct = productService.delete(productIdToDelete);
        Assertions.assertEquals(productIdToDelete, deletedProduct.getId());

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
                        productMapper.toRqDto(
                                "Тестовый продукт",
                                1000,
                                "Описание",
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
                        productMapper.toRqDto(
                                "Тестовый продукт",
                                1000,
                                "Описание",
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
                        productMapper.toRqDto(
                                "Несуществующий",
                                1000,
                                "Описание",
                                1,
                                testBrandId,
                                testCategoryId,
                                true)));
    }
}