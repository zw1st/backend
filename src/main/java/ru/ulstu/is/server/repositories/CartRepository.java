package ru.ulstu.is.server.repositories;

import org.springframework.stereotype.Repository;
import ru.ulstu.is.server.entities.CartEntity;
import org.springframework.data.jpa.repository.JpaRepository;

@Repository
public interface CartRepository extends JpaRepository<CartEntity, String> {
}
