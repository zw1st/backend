package ru.ulstu.is.server.service;

import java.util.List;

import org.springframework.stereotype.Service;

import ru.ulstu.is.server.api.category.CategoryRq;
import ru.ulstu.is.server.api.category.CategoryRs;
import ru.ulstu.is.server.entities.CategoryEntity;
import ru.ulstu.is.server.error.NotFoundException;
import ru.ulstu.is.server.mapper.CategoryMapper;
import ru.ulstu.is.server.repositories.CategoryRepository;

@Service
public class CategoryService {
    private final CategoryRepository categoryRepository;
    private final CategoryMapper mapper;

    public CategoryService(CategoryRepository categoryRepository, CategoryMapper categoryMapper) {
        this.categoryRepository = categoryRepository;
        this.mapper = categoryMapper;
    }

    public CategoryEntity getEntity(String id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new NotFoundException(CategoryEntity.class, id));
    }

    public List<CategoryRs> getAll() {
        return mapper.toRsDtoList(categoryRepository.findAll());
    }

    public CategoryRs get(String id) {
        return mapper.toRsDto(getEntity(id));
    }

    public CategoryRs create(CategoryRq dto) {
        CategoryEntity entity = new CategoryEntity(dto.getName());
        entity = categoryRepository.save(entity);
        return mapper.toRsDto(entity);
    }

    public CategoryRs update(String id, CategoryRq dto) {
        CategoryEntity entity = getEntity(id);
        entity.setName(dto.getName());
        entity = categoryRepository.save(entity);
        return mapper.toRsDto(entity);
    }

    public CategoryRs delete(String id) {
        final CategoryEntity entity = getEntity(id);
        categoryRepository.delete(entity);
        return mapper.toRsDto(entity);

    }
}
