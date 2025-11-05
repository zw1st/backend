package ru.ulstu.is.server.repositories;

import org.springframework.stereotype.Repository;
import org.springframework.data.jpa.repository.JpaRepository;
import ru.ulstu.is.server.entities.BrandEntity;

@Repository
public interface BrandRepository extends JpaRepository<BrandEntity, String> {
}
