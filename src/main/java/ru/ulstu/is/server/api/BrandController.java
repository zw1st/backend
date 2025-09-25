package ru.ulstu.is.server.api;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.ConcurrentLinkedQueue;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import ru.ulstu.is.server.api.Dtos.BrandDto;
import ru.ulstu.is.server.api.ExampleEntities.NotFoundException;
import ru.ulstu.is.server.configuration.Constants;

@RestController
@RequestMapping(Constants.API_URL + "/brands")
public class BrandController {
    public static final String URL = "/brand";
    private final Logger log = LoggerFactory.getLogger(BrandController.class);
    private final ConcurrentLinkedQueue<BrandDto> brands;

    public BrandController() {
        this.brands = new ConcurrentLinkedQueue<>(
                List.of(new BrandDto(generateId(), "nike"), new BrandDto(generateId(), "samsung"),
                        new BrandDto(generateId(), "nestle")));
    }

    @GetMapping
    public List<BrandDto> getAll() {
        return brands.stream().toList();
    }

    @GetMapping("/{id}")
    public BrandDto get(@PathVariable String id) {
        return brands.stream()
                .filter(brand -> brand.getId().compareTo(id) == 0)
                .findAny()
                .orElseThrow(() -> new NotFoundException(BrandDto.class, id));
    }

    @GetMapping("/search")
    public BrandDto getByName(@RequestParam String name) {
        return brands.stream()
                .filter(brand -> brand.getName().compareTo(name) == 0)
                .findAny()
                .orElseThrow(() -> new NotFoundException(BrandDto.class, name));
    }

    @PostMapping
    public BrandDto create(@RequestBody BrandDto newBrand) {
        newBrand.setId(generateId());
        brands.add(newBrand);
        return newBrand;
    }

    private String generateId() {
        return UUID.randomUUID().toString().substring(0, 4); // например
    }
}
