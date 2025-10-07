package ru.ulstu.is.server;

import java.util.UUID;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.MethodOrderer.OrderAnnotation;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import ru.ulstu.is.server.api.brand.BrandRs;
import ru.ulstu.is.server.error.NotFoundException;
import ru.ulstu.is.server.mapper.BrandMapper;
import ru.ulstu.is.server.service.BrandService;

@SpringBootTest
@TestMethodOrder(OrderAnnotation.class)
public class BrandServiceTest {
    @Autowired
    private BrandService brandService;
    @Autowired
    private BrandMapper mapper;

    private String generateId() {
        return UUID.randomUUID().toString().substring(0, 4); // например
    }

    @Test
    void getTest() {
        Assertions.assertThrows(NotFoundException.class, () -> brandService.get(generateId()));
    }

    @Test
    @Order(1)
    void createTest() {
        brandService.create(mapper.toRqDto("NIKE"));
        brandService.create(mapper.toRqDto("ADIDAS"));
        final BrandRs dto = brandService.create(mapper.toRqDto("SAMSUNG"));
        final String id = dto.getId();

        Assertions.assertEquals(3, brandService.getAll().size());

        final BrandRs assertEntity = brandService.get(id);
        Assertions.assertEquals(assertEntity.getId(), dto.getId());
        Assertions.assertEquals(assertEntity.getName(), dto.getName());
    }

    @Test
    @Order(2)
    void updateTest() {
        BrandRs dto = brandService.create(mapper.toRqDto("APPLE"));
        final String test = "TEST";
        final String oldName = dto.getName();
        final String id = dto.getId();

        BrandRs newEntity = brandService.update(id, mapper.toRqDto(test));

        Assertions.assertEquals(4, brandService.getAll().size());
        Assertions.assertEquals(test, newEntity.getName());
        Assertions.assertNotEquals(oldName, newEntity.getName());

        final BrandRs cmpEntity = brandService.get(id);
        Assertions.assertEquals(newEntity.getId(), cmpEntity.getId());
        Assertions.assertEquals(newEntity.getName(), cmpEntity.getName());
    }

    @Test
    @Order(3)
    void deleteTest() {
        BrandRs dto = brandService.create(mapper.toRqDto("APPLE"));

        brandService.delete(dto.getId());
        Assertions.assertEquals(4, brandService.getAll().size());
    }
}
