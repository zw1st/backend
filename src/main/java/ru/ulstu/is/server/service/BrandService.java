package ru.ulstu.is.server.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import ru.ulstu.is.server.api.brand.BrandRq;
import ru.ulstu.is.server.api.brand.BrandRs;
import ru.ulstu.is.server.entities.BrandEntity;
import ru.ulstu.is.server.error.NotFoundException;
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

    @Transactional(readOnly = true)
    public List<BrandRs> getAll() {
        return BrandRs.fromList(repository.findAll());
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
}
