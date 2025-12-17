package ru.ulstu.is.server.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import ru.ulstu.is.server.api.brand.BrandRq;
import ru.ulstu.is.server.api.brand.BrandRs;
import ru.ulstu.is.server.entities.BrandEntity;
import ru.ulstu.is.server.entities.projections.BrandStatsProjection;
import ru.ulstu.is.server.error.NotFoundException;
import ru.ulstu.is.server.pagable.PageRs;
import ru.ulstu.is.server.repositories.BrandRepository;

@Service
public class BrandService {
    private final BrandRepository repository;

    public BrandService(BrandRepository repository) {
        this.repository = repository;
    }

    @Transactional(propagation = Propagation.MANDATORY)
    public BrandEntity getEntity(String id) {
        return repository.findById(id)
                .orElseThrow(() -> new NotFoundException(BrandEntity.class, id));
    }

    // метод для mvc, можно в целом вырезать
    public PageRs<BrandRs> searchByName(String name, Pageable pageable) {
        Page<BrandEntity> allBrands = repository.findAll(pageable);

        List<BrandEntity> filtered = allBrands.getContent().stream()
                .filter(brand -> brand.getName().toLowerCase().contains(name.toLowerCase()))
                .collect(Collectors.toList());

        Page<BrandEntity> filteredPage = new PageImpl<>(
                filtered,
                pageable,
                filtered.size());

        return PageRs.from(filteredPage, BrandRs::from);
    }

    @Transactional(readOnly = true)
    public PageRs<BrandRs> search(String query, Pageable pageable) {
        return PageRs.from(repository.findByNameContainingIgnoreCase(query, pageable), BrandRs::from);
    }

    @Transactional(readOnly = true)
    public PageRs<BrandRs> getAll(Pageable pageable) {
        return PageRs.from(repository.findAll(pageable), BrandRs::from);
    }

    @Transactional(readOnly = true)
    public BrandRs get(String id) {
        final BrandEntity entity = getEntity(id);
        return BrandRs.from(entity);
    }

    @Transactional
    public BrandRs create(BrandRq dto) {
        BrandEntity entity = new BrandEntity(dto.name());
        entity = repository.save(entity);
        return BrandRs.from(entity);
    }

    @Transactional
    public BrandRs update(String id, BrandRq dto) {
        BrandEntity entity = getEntity(id);
        entity.setName(dto.name());
        entity = repository.save(entity);
        return BrandRs.from(entity);
    }

    @Transactional
    public BrandRs delete(String id) {
        final BrandEntity entity = getEntity(id);
        repository.delete(entity);
        return BrandRs.from(entity);
    }

    @Transactional(readOnly = true)
    public List<BrandStatsProjection> getStatistics() {
        return repository.getBrandStatistics();
    }
}
