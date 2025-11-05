package ru.ulstu.is.server.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import ru.ulstu.is.server.entities.ProductEntity;
import ru.ulstu.is.server.entities.projections.BrandStatsProjection;

@Repository
public interface ProductRepository extends JpaRepository<ProductEntity, String> {

    @Query("SELECT b.name as brandName, COUNT(p) as productCount, AVG(p.price) as avgPrice " +
            "FROM ProductEntity p JOIN p.brand b " +
            "GROUP BY b.id, b.name " +
            "HAVING COUNT(p) > 0 " +
            "ORDER BY COUNT(p) DESC")
    List<BrandStatsProjection> getBrandStatistics();
}
