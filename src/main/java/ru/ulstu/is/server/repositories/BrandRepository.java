package ru.ulstu.is.server.repositories;

import org.springframework.stereotype.Repository;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import ru.ulstu.is.server.entities.BrandEntity;
import ru.ulstu.is.server.entities.projections.BrandStatsProjection;

@Repository
public interface BrandRepository extends JpaRepository<BrandEntity, String> {

    @Query("SELECT b.name as brandName, COUNT(p) as productCount, AVG(p.price) as avgPrice " +
            "FROM ProductEntity p JOIN p.brand b " +
            "GROUP BY b.id, b.name " +
            "HAVING COUNT(p) > 0 " +
            "ORDER BY COUNT(p) DESC")
    List<BrandStatsProjection> getBrandStatistics();

    Page<BrandEntity> findByNameContainingIgnoreCase(String query, Pageable pageable);
}
