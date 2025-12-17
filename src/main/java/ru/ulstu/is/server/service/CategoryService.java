package ru.ulstu.is.server.service;

import java.util.List;

import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import ru.ulstu.is.server.api.category.CategoryRq;
import ru.ulstu.is.server.api.category.CategoryRs;
import ru.ulstu.is.server.entities.CategoryEntity;
import ru.ulstu.is.server.entities.projections.CategoryStatsProjection;
import ru.ulstu.is.server.error.NotFoundException;
import ru.ulstu.is.server.pagable.PageRs;
import ru.ulstu.is.server.repositories.CategoryRepository;

@Service
public class CategoryService {
    private final CategoryRepository categoryRepository;

    public CategoryService(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    @Transactional(propagation = Propagation.MANDATORY)
    public CategoryEntity getEntity(String id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new NotFoundException(CategoryEntity.class, id));
    }

    @Transactional(readOnly = true)
    public PageRs<CategoryRs> getAll(Pageable pagable) {
        return PageRs.from(categoryRepository.findAll(pagable), CategoryRs::from);
    }

    @Transactional(readOnly = true)
    public PageRs<CategoryRs> search(String query, Pageable pageable) {
        return PageRs.from(categoryRepository.findByNameContainingIgnoreCase(query, pageable), CategoryRs::from);
    }

    @Transactional(readOnly = true)
    public CategoryRs get(String id) {
        return CategoryRs.from(getEntity(id));
    }

    @Transactional
    public CategoryRs create(CategoryRq dto) {
        CategoryEntity entity = new CategoryEntity(dto.name());
        entity = categoryRepository.save(entity);
        return CategoryRs.from(entity);
    }

    @Transactional
    public CategoryRs update(String id, CategoryRq dto) {
        CategoryEntity entity = getEntity(id);
        entity.setName(dto.name());
        entity = categoryRepository.save(entity);
        return CategoryRs.from(entity);
    }

    @Transactional
    public CategoryRs delete(String id) {
        final CategoryEntity entity = getEntity(id);
        categoryRepository.delete(entity);
        return CategoryRs.from(entity);
    }

    @Transactional(readOnly = true)
    public List<CategoryStatsProjection> getStatistics() {
        return categoryRepository.getCategoryStatistics();
    }
}
