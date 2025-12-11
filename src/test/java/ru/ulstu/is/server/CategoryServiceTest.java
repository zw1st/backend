package ru.ulstu.is.server;

import java.util.UUID;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.MethodOrderer.OrderAnnotation;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import ru.ulstu.is.server.api.category.CategoryRq;
import ru.ulstu.is.server.api.category.CategoryRs;
import ru.ulstu.is.server.error.NotFoundException;
import ru.ulstu.is.server.service.CategoryService;

@SpringBootTest
@TestMethodOrder(OrderAnnotation.class)
public class CategoryServiceTest {
    @Autowired
    private CategoryService categoryService;

    private String generateId() {
        return UUID.randomUUID().toString().substring(0, 4); // например
    }

    @Test
    void getTest() {
        Assertions.assertThrows(NotFoundException.class, () -> categoryService.get(generateId()));
    }

    // @Test
    // @Order(1)
    // void createTest() {
    // categoryService.create(new CategoryRq("Товары для дома"));
    // categoryService.create(new CategoryRq("Техника"));
    // final CategoryRs dto = categoryService.create(new CategoryRq("Обувь"));
    // final String id = dto.id();

    // Assertions.assertEquals(3, categoryService.getAll().size());

    // final CategoryRs assertEntity = categoryService.get(id);
    // Assertions.assertEquals(assertEntity.id(), dto.id());
    // Assertions.assertEquals(assertEntity.name(), dto.name());
    // }

    // @Test
    // @Order(2)
    // void updateTest() {
    // CategoryRs dto = categoryService.create(new CategoryRq("Одежда"));
    // final String test = "TEST";
    // final String oldName = dto.name();
    // final String id = dto.id();

    // CategoryRs newEntity = categoryService.update(id, new CategoryRq(test));

    // Assertions.assertEquals(4, categoryService.getAll().size());
    // Assertions.assertEquals(test, newEntity.name());
    // Assertions.assertNotEquals(oldName, newEntity.name());

    // final CategoryRs cmpEntity = categoryService.get(id);
    // Assertions.assertEquals(newEntity.id(), cmpEntity.id());
    // Assertions.assertEquals(newEntity.name(), cmpEntity.name());
    // }

    // @Test
    // @Order(3)
    // void deleteTest() {
    // CategoryRs dto = categoryService.create(new CategoryRq("Косметика"));

    // categoryService.delete(dto.id());
    // Assertions.assertEquals(4, categoryService.getAll().size());
    // }
}
