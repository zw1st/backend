package ru.ulstu.is.server.api.category;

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

import ru.ulstu.is.server.api.ExampleEntities.NotFoundException;
import ru.ulstu.is.server.configuration.Constants;
import ru.ulstu.is.server.dtos.CategoryDto;

@RestController
@RequestMapping(Constants.API_URL + "/categories")
public class CategoryController {
    public static final String URL = "/category";
    private final Logger log = LoggerFactory.getLogger(CategoryController.class);
    private final ConcurrentLinkedQueue<CategoryDto> categories;

    public CategoryController() {
        this.categories = new ConcurrentLinkedQueue<>(List.of(new CategoryDto(generateId(), "бытовая техника"),
                new CategoryDto(generateId(), "одежда и обувь"),
                new CategoryDto(generateId(), "обучение")));
    }

    @GetMapping
    public List<CategoryDto> getAll() {
        return categories.stream().toList();
    }

    @GetMapping("/{id}")
    public CategoryDto get(@PathVariable String id) {
        return categories.stream()
                .filter(category -> category.getId().compareTo(id) == 0)
                .findAny()
                .orElseThrow(() -> new NotFoundException(CategoryDto.class, id));
    }

    @GetMapping("/search")
    public CategoryDto getByName(@RequestParam String name) {
        return categories.stream()
                .filter(category -> category.getName().compareTo(name) == 0)
                .findAny()
                .orElseThrow(() -> new NotFoundException(CategoryDto.class, name));
    }

    @PostMapping
    public CategoryDto create(@RequestBody CategoryDto newCategory) {
        if (newCategory == null) {
            throw new IllegalArgumentException("Category cannot be null");
        }
        newCategory.setId(generateId());
        categories.add(newCategory);
        return newCategory;
    }

    private String generateId() {
        return UUID.randomUUID().toString().substring(0, 4); // например
    }
}
