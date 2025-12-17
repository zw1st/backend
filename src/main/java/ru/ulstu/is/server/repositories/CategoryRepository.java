package ru.ulstu.is.server.repositories;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import ru.ulstu.is.server.entities.CategoryEntity;
import ru.ulstu.is.server.entities.projections.CategoryStatsProjection;

@Repository
public interface CategoryRepository extends JpaRepository<CategoryEntity, String> {

    @Query("SELECT c.name as categoryName, COUNT(p) as productCount, AVG(p.price) as avgPrice " +
            "FROM ProductEntity p JOIN p.category c " +
            "GROUP BY c.id, c.name " +
            "HAVING COUNT(p) > 0 " +
            "ORDER BY COUNT(p) DESC")
    List<CategoryStatsProjection> getCategoryStatistics();

    Page<CategoryEntity> findByNameContainingIgnoreCase(String query, Pageable pageable);
}
