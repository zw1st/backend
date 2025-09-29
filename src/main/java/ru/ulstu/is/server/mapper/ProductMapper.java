package ru.ulstu.is.server.mapper;

import java.util.List;
import java.util.stream.StreamSupport;

import org.springframework.stereotype.Component;

import ru.ulstu.is.server.api.product.ProductRq;
import ru.ulstu.is.server.api.product.ProductRs;
import ru.ulstu.is.server.entities.ProductEntity;

@Component
public class ProductMapper {
    private final BrandMapper brandMapper;
    private final CategoryMapper categoryMapper;

    public ProductMapper(BrandMapper brandMapper, CategoryMapper categoryMapper) {
        this.brandMapper = brandMapper;
        this.categoryMapper = categoryMapper;
    }

    public ProductRq toRqDto(String name, int price, String description, int quantity, String brandId,
            String CategoryId, boolean inStock) {
        ProductRq rq = new ProductRq();
        rq.setName(name);
        rq.setPrice(price);
        rq.setDescription(description);
        rq.setQuantity(quantity);
        rq.setBrandId(brandId);
        rq.setCategoryId(CategoryId);
        rq.setInStock(inStock);
        return rq;
    }

    public ProductRs toRsDto(ProductEntity productEntity) {
        ProductRs rs = new ProductRs();
        rs.setId(productEntity.getId());
        rs.setName(productEntity.getName());
        rs.setPrice(productEntity.getPrice());
        rs.setDescription(productEntity.getDescription());
        rs.setQuantity(productEntity.getQuantity());
        rs.setBrand(brandMapper.toRsDto(productEntity.getBrand()));
        rs.setCategory(categoryMapper.toRsDto(productEntity.getCategory()));
        rs.setInStock(productEntity.isInStock());
        return rs;
    }

    public List<ProductRs> toRsDtoList(Iterable<ProductEntity> entities) {
        return StreamSupport.stream(entities.spliterator(), false)
                .map(this::toRsDto)
                .toList();
    }
}
