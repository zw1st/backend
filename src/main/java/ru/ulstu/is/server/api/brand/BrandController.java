package ru.ulstu.is.server.api.brand;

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
import ru.ulstu.is.server.entities.projections.BrandStatsProjection;
import ru.ulstu.is.server.pagable.PageHelper;
import ru.ulstu.is.server.pagable.PageRs;
import ru.ulstu.is.server.service.BrandService;

@RestController
@RequestMapping(Constants.API_URL + BrandController.URL)
public class BrandController {
    public static final String URL = "/brands";
    private final BrandService brandService;

    public BrandController(BrandService brandService) {
        this.brandService = brandService;
    }

    @GetMapping()
    public PageRs<BrandRs> getAll(
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "1") @Min(1) int page,
            @RequestParam(defaultValue = "6") @Min(1) int size) {
        if (search == null || search.trim().isEmpty()) {
            return brandService.getAll(PageHelper.toPageable(page, size));
        }
        return brandService.search(search, PageHelper.toPageable(page, size));
    }

    @GetMapping("/{id}")
    public BrandRs get(@PathVariable String id) {
        return brandService.get(id);
    }

    @PostMapping()
    public BrandRs create(@RequestBody @Valid BrandRq entity) {
        return brandService.create(entity);
    }

    @PutMapping("/{id}")
    public BrandRs update(@PathVariable String id, @RequestBody @Valid BrandRq entity) {
        return brandService.update(id, entity);
    }

    @DeleteMapping("/{id}")
    public BrandRs delete(@PathVariable String id) {
        return brandService.delete(id);
    }

    @GetMapping("/brandStatistics")
    public List<BrandStatsProjection> getStatistics() {// @PathVariable String id
        return brandService.getStatistics();
    }
}
