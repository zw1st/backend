package ru.ulstu.is.server.service;

import java.util.List;

import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import ru.ulstu.is.server.api.product.ProductRq;
import ru.ulstu.is.server.api.product.ProductRs;
import ru.ulstu.is.server.entities.BrandEntity;
import ru.ulstu.is.server.entities.CategoryEntity;
import ru.ulstu.is.server.entities.ProductEntity;
import ru.ulstu.is.server.error.NotFoundException;
import ru.ulstu.is.server.pagable.PageRs;
import ru.ulstu.is.server.repositories.ProductRepository;

@Service
public class ProductService {
    private final ProductRepository productRepository;
    private final CategoryService categoryService;
    private final BrandService brandService;

    public ProductService(ProductRepository productRepository,
            CategoryService categoryService, BrandService brandService) {
        this.productRepository = productRepository;
        this.categoryService = categoryService;
        this.brandService = brandService;
    }

    @Transactional(propagation = Propagation.MANDATORY)
    public ProductEntity getEntity(String id) {
        return productRepository.findById(id).orElseThrow(() -> new NotFoundException(ProductEntity.class, id));
    }

    @Transactional(readOnly = true)
    public PageRs<ProductRs> getAll(Pageable pageable) {
        return PageRs.from(productRepository.findAll(pageable), ProductRs::from);
    }

    @Transactional(readOnly = true)
    public PageRs<ProductRs> search(String query, Pageable pageable) {
        return PageRs.from(productRepository.findByNameContainingIgnoreCase(query, pageable), ProductRs::from);
    }

    @Transactional(readOnly = true)
public PageRs<ProductRs> searchWithFilters(
        String search,
        Boolean inStock,
        Integer minPrice,
        Integer maxPrice,
        List<String> brandIds,
        List<String> categoryIds,
        Pageable pageable) {
    
    return PageRs.from(
        productRepository.searchWithFilters(
            search, inStock, minPrice, maxPrice, brandIds, categoryIds, pageable
        ),
        ProductRs::from
    );
}

    @Transactional(readOnly = true)
    public ProductRs get(String id) {
        return ProductRs.from(getEntity(id));
    }

    @Transactional
    public ProductRs create(ProductRq dto) {
        final BrandEntity brandEntity = brandService.getEntity(dto.brandId());
        final CategoryEntity categoryEntity = categoryService.getEntity(dto.categoryId());
        ProductEntity entity = new ProductEntity(
                dto.name(),
                dto.price(),
                dto.description(),
                dto.imageUrl(),
                dto.quantity(),
                categoryEntity,
                brandEntity,
                dto.quantity() > 0);
        entity = productRepository.save(entity);

        brandEntity.addToProducts(entity); // добавление в бренд (двунаправленная связь)
        return ProductRs.from(entity);
    }

    @Transactional
    public ProductRs update(String id, ProductRq dto) {
        ProductEntity entity = getEntity(id);
        entity.setName(dto.name());
        entity.setPrice(dto.price());
        entity.setDescription(dto.description());
        entity.setImageUrl(dto.imageUrl());
        entity.setQuantity(dto.quantity());
        entity.setCategory(categoryService.getEntity(dto.categoryId()));

        if (entity.getBrand().getId() != dto.brandId()) {
            final BrandEntity brandEntity = brandService.getEntity(dto.brandId());
            brandEntity.deleteFromProducts(entity); // удалить надо
            brandService.getEntity(dto.brandId()).addToProducts(entity); // добавление в бренд (двунаправленная
                                                                         // связь)
            // entity.setBrand(brandEntity); <-- это уже есть в методе addToProducts
        }
        entity.setInStock();
        entity = productRepository.save(entity);
        return ProductRs.from(entity);
    }

    @Transactional
    public ProductRs delete(String id) {
        final ProductEntity entity = getEntity(id);
        productRepository.delete(entity);
        return ProductRs.from(entity);
    }
}
