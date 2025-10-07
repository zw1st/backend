package ru.ulstu.is.server;

import java.util.UUID;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.MethodOrderer.OrderAnnotation;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import ru.ulstu.is.server.api.category.CategoryRs;
import ru.ulstu.is.server.error.NotFoundException;
import ru.ulstu.is.server.mapper.CategoryMapper;
import ru.ulstu.is.server.service.CategoryService;

@SpringBootTest
@TestMethodOrder(OrderAnnotation.class)
public class CategoryServiceTest {
    @Autowired
    private CategoryService categoryService;
    @Autowired
    private CategoryMapper mapper;

    private String generateId() {
        return UUID.randomUUID().toString().substring(0, 4); // например
    }

    @Test
    void getTest() {
        Assertions.assertThrows(NotFoundException.class, () -> categoryService.get(generateId()));
    }

    @Test
    @Order(1)
    void createTest() {
        categoryService.create(mapper.toRqDto("Товары для дома"));
        categoryService.create(mapper.toRqDto("Техника"));
        final CategoryRs dto = categoryService.create(mapper.toRqDto("Обувь"));
        final String id = dto.getId();

        Assertions.assertEquals(3, categoryService.getAll().size());

        final CategoryRs assertEntity = categoryService.get(id);
        Assertions.assertEquals(assertEntity.getId(), dto.getId());
        Assertions.assertEquals(assertEntity.getName(), dto.getName());
    }

    @Test
    @Order(2)
    void updateTest() {
        CategoryRs dto = categoryService.create(mapper.toRqDto("Одежда"));
        final String test = "TEST";
        final String oldName = dto.getName();
        final String id = dto.getId();

        CategoryRs newEntity = categoryService.update(id, mapper.toRqDto(test));

        Assertions.assertEquals(4, categoryService.getAll().size());
        Assertions.assertEquals(test, newEntity.getName());
        Assertions.assertNotEquals(oldName, newEntity.getName());

        final CategoryRs cmpEntity = categoryService.get(id);
        Assertions.assertEquals(newEntity.getId(), cmpEntity.getId());
        Assertions.assertEquals(newEntity.getName(), cmpEntity.getName());
    }

    @Test
    @Order(3)
    void deleteTest() {
        CategoryRs dto = categoryService.create(mapper.toRqDto("Косметика"));

        categoryService.delete(dto.getId());
        Assertions.assertEquals(4, categoryService.getAll().size());
    }
}
