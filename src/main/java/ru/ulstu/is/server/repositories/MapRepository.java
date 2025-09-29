package ru.ulstu.is.server.repositories;

import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentNavigableMap;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.concurrent.atomic.AtomicLong;

import ru.ulstu.is.server.entities.BaseEntity;

public abstract class MapRepository<E extends BaseEntity> implements CommonRepository<E, String> {
    private final ConcurrentNavigableMap<String, E> entities = new ConcurrentSkipListMap<>();

    protected MapRepository() {
    }

    private boolean isNew(E entity) {
        return Objects.isNull(entity.getId());
    }

    private E create(E entity) {
        final String lastId = generateId();
        entity.setId(lastId);
        entities.put(lastId, entity);
        return entity;
    }

    private E update(E entity) {
        if (findById(entity.getId()).isEmpty()) {
            return null;
        }
        entities.put(entity.getId(), entity);
        return entity;
    }

    @Override
    public Iterable<E> findAll() {
        return entities.values();
    }

    @Override
    public Optional<E> findById(String id) {
        return Optional.ofNullable(entities.get(id));
    }

    @Override
    public E save(E entity) {
        if (isNew(entity)) {
            return create(entity);
        }
        return update(entity);
    }

    @Override
    public void delete(E entity) {
        if (findById(entity.getId()).isEmpty()) {
            return;
        }
        entities.remove(entity.getId());
    }

    @Override
    public void deleteAll() {
        entities.clear();
    }

    private String generateId() {
        return UUID.randomUUID().toString().substring(0, 4); // например
    }
}
