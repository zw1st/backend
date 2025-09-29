package ru.ulstu.is.server.mapper;

import java.util.List;
import java.util.stream.StreamSupport;

import org.springframework.stereotype.Component;

import ru.ulstu.is.server.api.category.CategoryRq;
import ru.ulstu.is.server.api.category.CategoryRs;
import ru.ulstu.is.server.entities.CategoryEntity;

@Component
public class CategoryMapper {
    public CategoryRq toRqDto(String name) {
        CategoryRq rq = new CategoryRq();
        rq.setName(name);
        return rq;
    }

    public CategoryRs toRsDto(CategoryEntity CategoryEntity) {
        CategoryRs rs = new CategoryRs();
        rs.setId(CategoryEntity.getId());
        rs.setName(CategoryEntity.getName());
        return rs;
    }

    public List<CategoryRs> toRsDtoList(Iterable<CategoryEntity> entities) {
        return StreamSupport.stream(entities.spliterator(), false)
                .map(this::toRsDto)
                .toList();
    }
}
