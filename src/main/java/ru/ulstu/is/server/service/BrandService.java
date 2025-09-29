package ru.ulstu.is.server.service;

import java.util.List;

import org.springframework.stereotype.Service;

import ru.ulstu.is.server.api.brand.BrandRq;
import ru.ulstu.is.server.api.brand.BrandRs;
import ru.ulstu.is.server.entities.BrandEntity;
import ru.ulstu.is.server.error.NotFoundException;
import ru.ulstu.is.server.mapper.BrandMapper;
import ru.ulstu.is.server.repositories.BrandRepository;

@Service
public class BrandService {
    private final BrandRepository repository;
    private final BrandMapper mapper;

    public BrandService(BrandRepository repository, BrandMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    public BrandEntity getEntity(String id) {
        return repository.findById(id)
                .orElseThrow(() -> new NotFoundException(BrandEntity.class, id));
    }

    public List<BrandRs> getAll() {
        return mapper.toRsDtoList(repository.findAll());
    }

    public BrandRs get(String id) {
        final BrandEntity entity = getEntity(id);
        return mapper.toRsDto(entity);
    }

    public BrandRs create(BrandRq dto) {
        BrandEntity entity = new BrandEntity(dto.getName());
        entity = repository.save(entity);
        return mapper.toRsDto(entity);
    }

    public BrandRs update(String id, BrandRq dto) {
        BrandEntity entity = getEntity(id);
        entity.setName(dto.getName());
        entity = repository.save(entity);
        return mapper.toRsDto(entity);
    }

    public BrandRs delete(String id) {
        final BrandEntity entity = getEntity(id);
        repository.delete(entity);
        return mapper.toRsDto(entity);
    }
}
