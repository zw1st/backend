package ru.ulstu.is.server.service;

import java.util.List;

import org.springframework.stereotype.Service;

import ru.ulstu.is.server.api.product.ProductRq;
import ru.ulstu.is.server.api.product.ProductRs;
import ru.ulstu.is.server.entities.BrandEntity;
import ru.ulstu.is.server.entities.CategoryEntity;
import ru.ulstu.is.server.entities.ProductEntity;
import ru.ulstu.is.server.error.NotFoundException;
import ru.ulstu.is.server.mapper.ProductMapper;
import ru.ulstu.is.server.repositories.ProductRepository;

@Service
public class ProductService {
    private final ProductMapper mapper;
    private final ProductRepository productRepository;
    private final CategoryService categoryService;
    private final BrandService brandService;

    public ProductService(ProductMapper mapper, ProductRepository productRepository,
            CategoryService categoryService, BrandService brandService) {
        this.mapper = mapper;
        this.productRepository = productRepository;
        this.categoryService = categoryService;
        this.brandService = brandService;
    }

    public ProductEntity getEntity(String id) {
        return productRepository.findById(id).orElseThrow(() -> new NotFoundException(ProductEntity.class, id));
    }

    public List<ProductRs> getAll() {
        return mapper.toRsDtoList(productRepository.findAll());
    }

    public ProductRs get(String id) {
        return mapper.toRsDto(getEntity(id));
    }

    public ProductRs create(ProductRq dto) {
        final BrandEntity brandEntity = brandService.getEntity(dto.getBrandId());
        final CategoryEntity categoryEntity = categoryService.getEntity(dto.getCategoryId());
        ProductEntity entity = new ProductEntity(
                dto.getName(),
                dto.getPrice(),
                dto.getDescription(),
                dto.getImageUrl(),
                dto.getQuantity(),
                categoryEntity,
                brandEntity,
                dto.getInStock());
        entity = productRepository.save(entity);

        brandEntity.addToProducts(entity); // добавление в бренд (двунаправленная связь)
        return mapper.toRsDto(entity);
    }

    public ProductRs update(String id, ProductRq dto) {
        ProductEntity entity = getEntity(id);
        entity.setName(dto.getName());
        entity.setPrice(dto.getPrice());
        entity.setDescription(dto.getDescription());
        entity.setImageUrl(dto.getImageUrl());
        entity.setQuantity(dto.getQuantity());
        entity.setCategory(categoryService.getEntity(dto.getCategoryId()));

        if (entity.getBrand().getId() != dto.getBrandId()) {
            final BrandEntity brandEntity = brandService.getEntity(dto.getBrandId());
            brandEntity.deleteFromProducts(brandEntity); // удалить надо

            brandService.getEntity(dto.getBrandId()).addToProducts(entity); // добавление в бренд (двунаправленная
                                                                            // связь)
        }
        entity.setInStock(dto.getInStock());
        entity = productRepository.save(entity);
        return mapper.toRsDto(entity);
    }

    public ProductRs delete(String id) {
        final ProductEntity entity = getEntity(id);
        productRepository.delete(entity);
        return mapper.toRsDto(entity);
    }
}
