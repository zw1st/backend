package ru.ulstu.is.server;

import java.util.UUID;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.MethodOrderer.OrderAnnotation;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import ru.ulstu.is.server.api.brand.BrandRq;
import ru.ulstu.is.server.api.brand.BrandRs;
import ru.ulstu.is.server.error.NotFoundException;
import ru.ulstu.is.server.service.BrandService;

@SpringBootTest
@TestMethodOrder(OrderAnnotation.class)
public class BrandServiceTest {
    @Autowired
    private BrandService brandService;

    private String generateId() {
        return UUID.randomUUID().toString().substring(0, 4); // например
    }

    @Test
    void getTest() {
        Assertions.assertThrows(NotFoundException.class, () -> brandService.get(generateId()));
    }

    // @Test
    // @Order(1)
    // void createTest() {
    // brandService.create(new BrandRq("NIKE"));
    // brandService.create(new BrandRq("ADIDAS"));
    // final BrandRs dto = brandService.create(new BrandRq("SAMSUNG"));
    // final String id = dto.id();

    // Assertions.assertEquals(3, brandService.getAll().size());

    // final BrandRs assertEntity = brandService.get(id);
    // Assertions.assertEquals(assertEntity.id(), dto.id());
    // Assertions.assertEquals(assertEntity.name(), dto.name());
    // }

    // @Test
    // @Order(2)
    // void updateTest() {
    // BrandRs dto = brandService.create(new BrandRq("APPLE"));
    // final String test = "TEST";
    // final String oldName = dto.name();
    // final String id = dto.id();

    // BrandRs newEntity = brandService.update(id, new BrandRq(test));

    // Assertions.assertEquals(4, brandService.getAll().size());
    // Assertions.assertEquals(test, newEntity.name());
    // Assertions.assertNotEquals(oldName, newEntity.name());

    // final BrandRs cmpEntity = brandService.get(id);
    // Assertions.assertEquals(newEntity.id(), cmpEntity.id());
    // Assertions.assertEquals(newEntity.name(), cmpEntity.name());
    // }

    // @Test
    // @Order(3)
    // void deleteTest() {
    // BrandRs dto = brandService.create(new BrandRq("APPLE"));

    // brandService.delete(dto.id());
    // Assertions.assertEquals(4, brandService.getAll().size());
    // }
}
