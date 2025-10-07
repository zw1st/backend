package ru.ulstu.is.server.api.brand;

import java.util.List;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import ru.ulstu.is.server.configuration.Constants;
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
    public List<BrandRs> getAll() {
        return brandService.getAll();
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
}
