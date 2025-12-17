package ru.ulstu.is.server.api.category;

import java.util.List;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import ru.ulstu.is.server.configuration.Constants;
import ru.ulstu.is.server.entities.projections.CategoryStatsProjection;
import ru.ulstu.is.server.pagable.PageHelper;
import ru.ulstu.is.server.pagable.PageRs;
import ru.ulstu.is.server.service.CategoryService;

@RestController
@RequestMapping(Constants.API_URL + CategoryController.URL)
public class CategoryController {
    public static final String URL = "/categories";
    private final CategoryService categoryService;

    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    @GetMapping()
    public PageRs<CategoryRs> getAll(
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "1") @Min(1) int page,
            @RequestParam(defaultValue = "6") @Min(1) int size) {
        if (search == null || search.trim().isEmpty()) {
            return categoryService.getAll(PageHelper.toPageable(page, size));
        }
        return categoryService.search(search, PageHelper.toPageable(page, size));
    }

    @GetMapping("/{id}")
    public CategoryRs get(@PathVariable String id) {
        return categoryService.get(id);
    }

    @PostMapping()
    public CategoryRs create(@RequestBody @Valid CategoryRq entity) {
        return categoryService.create(entity);
    }

    @PutMapping("/{id}")
    public CategoryRs update(@PathVariable String id, @RequestBody @Valid CategoryRq entity) {
        return categoryService.update(id, entity);
    }

    @DeleteMapping("/{id}")
    public CategoryRs delete(@PathVariable String id) {
        return categoryService.delete(id);
    }

    @GetMapping("/categoryStatistics")
    public List<CategoryStatsProjection> getStatistics() {// @PathVariable String id
        return categoryService.getStatistics();
    }
}
